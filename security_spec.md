# Security Specification: Samudera Kepri Firestore

## 1. Data Invariants
1. **Owner-Only User Profile & PII Isolation**: A document at `/users/{userId}` can only be read, created, updated, or deleted by the verified authenticated user whose `request.auth.uid == userId`. Collection listing (`/users`) is disabled (`allow list: if false`) to prevent PII scraping.
2. **Master Gate for Bookmarks**: A bookmark document at `/users/{userId}/bookmarks/{articleId}` cannot exist or be accessed unless the parent `/users/{userId}` document exists (`exists(...)`) and `request.auth.uid == userId == data.userId`.
3. **Immutable Ownership & Timestamps**: `uid`, `createdAt`, `userId`, `articleId`, and `savedAt` cannot be modified after creation. Server time (`request.time`) is strictly enforced on creation and `updatedAt` updates.
4. **Strict Payload Keys & Bounds**: Every write must match exact allowlisted keys (`hasAll` + `hasOnly` on create, `affectedKeys().hasOnly(...)` on update) and enforce `maxLength` / numeric range / regex ID checks synchronized with `firebase-blueprint.json`.
5. **Terminal Gelar Fakta Flag**: Once `hasGelarFaktaAccess` becomes `true`, it cannot be downgraded or tampered with outside its explicit action branch, and cannot be forged for another user.

## 2. The "Dirty Dozen" Payloads (Adversarial Verification Matrix)
1. **Unauthenticated Profile Read**: Unauthenticated client requests `get(/users/uid_1)` -> `PERMISSION_DENIED`.
2. **Cross-User Profile Read (PII Leak)**: `uid_2` requests `get(/users/uid_1)` -> `PERMISSION_DENIED`.
3. **User Collection Enumeration**: Authenticated `uid_1` requests `list(/users)` -> `PERMISSION_DENIED`.
4. **Unverified Email Write**: Authenticated user with `email_verified: false` attempts `set(/users/uid_1, ...)` -> `PERMISSION_DENIED`.
5. **Identity Spoofing on Create**: `uid_1` attempts to create `/users/uid_1` with `uid: "uid_2"` -> `PERMISSION_DENIED`.
6. **Shadow Field Injection on Create**: `uid_1` creates `/users/uid_1` including extra field `isAdmin: true` -> `PERMISSION_DENIED`.
7. **Client Timestamp Forgery**: `uid_1` creates `/users/uid_1` with backdated `createdAt` (`!= request.time`) -> `PERMISSION_DENIED`.
8. **ID Poisoning**: `uid_1` attempts to create `/users/uid_1/bookmarks/bad$id!@#` -> `PERMISSION_DENIED`.
9. **Orphaned Bookmark Write**: `uid_1` attempts to create `/users/uid_1/bookmarks/wp-1` when `/users/uid_1` does not exist -> `PERMISSION_DENIED`.
10. **Immutable Field Tampering on Update**: `uid_1` updates `/users/uid_1` attempting to alter `createdAt` or `uid` -> `PERMISSION_DENIED`.
11. **Value Poisoning (Oversized String / Out-of-Range Scale)**: `uid_1` updates `fontSizeScale: 99` or `displayName` of 500 chars -> `PERMISSION_DENIED`.
12. **Bookmark Cross-Owner List Query**: `uid_2` queries `/users/uid_1/bookmarks` -> `PERMISSION_DENIED`.
