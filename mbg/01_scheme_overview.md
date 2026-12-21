# MBG — Scheme Overview

## What it is

Under **DAY-NULM** (Deendayal Antyodaya Yojana – National Urban Livelihoods Mission), the corporation gives an
**additional revolving fund** (extra working capital) to:

1. **SHG — Self Help Group**: a group of women (typically 10–20 members).
2. **ALF — Area Level Federation**: a federation of constituent SHGs (typically 17–20 SHGs), registered with the
   Charity Commissioner, run by an executive committee of 11–13 members.

## Amount rules

### SHG
- `members × ₹2,000`, capped at a **ceiling of ₹25,000 per SHG**.
- If the SHG already received a revolving fund under NULM, that amount is **deducted**.
- `net payable = min(members × 2000, 25000) − (NULM amount already received)`

### ALF
- `constituent SHGs × ₹10,000`, capped at a **ceiling of ₹1,25,000 per ALF**.
- `net payable = min(SHGs × 10000, 125000)`

## Application numbers

- SHG: `MBG-SHG-YYYY-NNNNNN`  (idgen format `MBG-SHG-[cy:yyyy]-[SEQ_MBG_SHG]`)
- ALF: `MBG-ALF-YYYY-NNNNNN`  (idgen format `MBG-ALF-[cy:yyyy]-[SEQ_MBG_ALF]`)

## Lifecycle

`DRAFT → (SUBMIT) → PENDING_VERIFICATION → (VERIFY) → PENDING_APPROVAL → (APPROVE) → APPROVED`

Side branches: `RETURN` sends it back to `DRAFT` for correction; `REJECT` ends at `REJECTED`.
See [04_mdms_and_workflow.md](04_mdms_and_workflow.md).
