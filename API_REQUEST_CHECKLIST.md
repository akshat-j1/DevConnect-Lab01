# API request checklist

Use Postman, curl, or an equivalent client with base URL `http://localhost:8080` and `Content-Type: application/json`. Follow the database/skill setup in [README.md](README.md).

Replace the numeric IDs below with actual IDs. Save the first developer ID as **D1**, a second developer ID as **D2**, a third developer with no projects as **D3**, and skill IDs as **S1/S2**. Choose an ID confirmed absent for unknown-ID checks. Use distinct email/phone values when creating additional developers.

## Developer requests

POST `/api/v1/developers` with the following body; expect `201` and save the returned `id` as D1. Repeat with distinct name/email/phone for D2 and D3.

```json
{
  "name": "Review Developer",
  "email": "review.one@example.com",
  "phoneNumber": "+919876543210",
  "bio": "Spring Boot developer",
  "yearsOfExperience": 1.5,
  "githubUrl": "https://github.com/akshat-j1",
  "linkedInUrl": "https://www.linkedin.com/in/review-developer",
  "skillIds": [1]
}
```

| Check | Request/action | Expected |
|---|---|---|
| Retrieve | GET `/api/v1/developers/D1` | `200`; same saved fields, generated ID/timestamps |
| List | GET `/api/v1/developers` | `200`; array contains D1 |
| Skill match | GET `/api/v1/developers/search?skill=java` after assigning Java's ID | `200`; D1 appears once, regardless of search case |
| No match | GET `/api/v1/developers/search?skill=NoSuchSkill` | `200`, `[]` |
| Full update | PUT `/api/v1/developers/D1` with the complete example body, changing name/experience and using S2 | `200`; editable values replaced, ID/createdAt preserved |
| PUT clearing | Repeat PUT with required fields only | `200`; optional URLs become null and skills become empty |
| Partial update | PATCH `/api/v1/developers/D1` with `{"bio":"Updated bio"}` | `200`; only bio and server update time change |
| Explicit null | PATCH D1 with `{"email":null}` | `200`; email unchanged |
| Skill replacement/clear | PATCH D1 with `{"skillIds":[1]}`, then `{"skillIds":[]}` | `200`; list replaces rather than appends, then clears |
| Unknown record | GET, PUT (complete body), PATCH with an absent developer ID | `404` |
| Create conflicts | POST using D1's email; separately POST using D1's phone | `409` in each case |
| Update conflicts | PUT/PATCH D1 using D2's email or phone | `409`; D1 unchanged |
| Missing skill | POST/PATCH with a nonexistent skill ID | `404`; no partial change |
| Invalid required input | POST/PUT without required profile fields | `400` |

## Project requests

POST `/api/v1/projects` using D1 as owner, D2 as a member, and S1 as the tech-stack ID. Expect `201`; save the returned project ID as **P1**.

```json
{
  "projectTitle": "Review Project",
  "description": "DevConnect API review",
  "ownerId": 1,
  "githubUrl": "https://github.com/akshat-j1/DevConnect-Lab01",
  "techStackIds": [1],
  "members": [
    {"developerId": 2, "role": "CONTRIBUTOR"}
  ]
}
```

| Check | Request/action | Expected |
|---|---|---|
| Retrieve/list | GET `/api/v1/projects/P1` and `/api/v1/projects` | `200`; saved project DTO and an array containing it |
| Skill match/no match | GET `/api/v1/projects/search?skill=java`; repeat with `NoSuchSkill` | `200`; matching projects once each, then `[]` |
| Owner/member lookup | GET `/api/v1/projects/developers/D1` and `/api/v1/projects/developers/D2` | `200`; P1 appears for both |
| No projects | GET `/api/v1/projects/developers/D3` | `200`, `[]` |
| No duplicates | PATCH P1 to include its owner as a member too; repeat owner lookup | P1 appears once |
| Full update | PUT `/api/v1/projects/P1` with all required fields, changed description, S2 and a retained member with role `MENTOR` | `200`; tech stack replaces, ID/createdAt and retained member joinedAt preserved |
| Partial update | PATCH P1 with `{"description":"Updated description"}` | `200`; all other fields unchanged |
| Explicit null | PATCH P1 with `{"ownerId":null,"members":null,"techStackIds":null}` | `200`; relationships unchanged |
| Membership replacement | PATCH P1 with a different member list, then GET removed/added members' project lists | Removed membership disappears; new membership appears |
| Clear lists | PATCH P1 with `{"techStackIds":[],"members":[]}` | `200`; skills/members empty in response and database |
| PUT clearing | PUT P1 with projectTitle, description and ownerId only | `200`; URL null, tech stack/members empty |
| Owner transfer | PATCH P1 with `ownerId` set to D3 | Ownership lookup and developer activeProjectCount reflect transfer |
| Unknown record | GET, PUT (complete body), PATCH with an absent project ID | `404` |
| Unknown developer | GET `/api/v1/projects/developers/UNKNOWN_ID` | `404` |
| Unknown relationship | POST/PUT/PATCH with nonexistent owner, skill, or member developer IDs | `404`; no partial changes |
| Duplicate membership | POST/PUT/PATCH with the same developerId twice in members | `409`; project unchanged |
| Invalid request | POST/PUT missing required fields; membership without role; nonpositive related ID | `400` |

## Persistence and response checks

- GET a developer and project after updating them; compare with PostgreSQL (`SELECT * FROM developers;`, `SELECT * FROM projects;`, and the skill/membership join tables).
- Stop the app with Ctrl+C, restart with `bash scripts/run-local.sh`, and retrieve the same IDs; saved fields and relationships must remain.
- Check both single and list responses against the README DTO fields: no nested developer/project entities or recursive relationships. ID, createdAt, updatedAt and joinedAt values are server-managed; sending ID/creation-time fields must not replace them.
- Empty skill searches return `[]`; missing `skill` query parameters or blank search values return `400`.

The implementation checks covered both modules and these behaviors, including Project restart persistence. Review requests intentionally create persisted records; use a local review database and unique profile details on repeat runs.
