# FOODORA Module Completion Checklist

A module is complete only when every applicable item below is implemented and tested.

| Check | Required evidence |
|---|---|
| Architecture | Controller, service interface, service implementation, repository, entity, request/response DTOs, mapper, enum, unit tests, integration tests |
| Security | Authentication and least-privilege authorization tests |
| Database | Migration, relationships, constraints, indexes, and transaction behavior |
| API | Validation, pagination/filtering where applicable, correct status codes, and documented endpoint |
| Frontend | Real API integration, loading/error/empty states, role routing |
| Verification | Clean build, tests, runtime probe, and progress update |

## Module Status

| Module | Status |
|---|---|
| auth | PARTIAL — JWT, BCrypt, refresh rotation, test users and profile endpoints implemented; password reset not implemented |
| food | PARTIAL — public listing/detail implemented; admin CRUD and category management missing |
| cart | PASS — persistent PostgreSQL cart, quantities, coupon, tax and delivery calculations runtime-verified |
| checkout address | PASS — authenticated add-address form, PostgreSQL persistence and address selection runtime-verified |
| order | PASS — idempotent server-calculated COD order creation, history/cancellation and lifecycle validation runtime-verified |
| payment | PARTIAL — COD PASS; Razorpay SDK order creation and signature verification implemented; live checkout credentials NOT TESTED |
| admin | PARTIAL — summary, food CRUD and delivery confirm/assign controls runtime-verified; remaining category/customer/admin CRUD work open |
| delivery | PASS — accept, reject, pickup, out-for-delivery and delivered transitions runtime-verified against PostgreSQL |
| tracking | NOT IMPLEMENTED |
| redis | NOT TESTED |
| kafka | NOT IMPLEMENTED |
| elasticsearch | NOT IMPLEMENTED |
| websocket | NOT IMPLEMENTED |
| docker | PARTIAL — infrastructure services defined; application services missing |
