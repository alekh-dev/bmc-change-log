# BMC Planning Module — FAQ Summary
> Prepared by Tattva Foundation | UPYOG Platform | UAT Phase

---

## 📌 Do Portals (2 Web Addresses)

| Portal | URL |
|---|---|
| **Citizen Portal** | https://uat.tattvafoundation.org/digit-ui/citizen |
| **Employee Portal** | https://uat.tattvafoundation.org/digit-ui/employee/bmc/aadhaarverify |

> **Note:** Ye UAT/testing links hain. Production (go-live) links BMC alag se share karegi.

**Languages:** English, Hindi (हिंदी), Marathi (मराठी)
> "Prabhag" = Ward, "Taluka" = District — ye Marathi mein hi rahega, by design.

---

## 🏛️ Welfare Schemes — Ek Nazar Mein

| Scheme | Kaun Apply Kar Sakta Hai | Fayda |
|---|---|---|
| **Women Empowerment** | Mahilaye + eligible transgender (Yellow/Orange ration card) | Income ke liye machine/equipment |
| **Women Skill Development** | Mahilaye (Yellow/Orange ration card + 10th pass) | Skill course; BMC ₹20,000 tak deta hai |
| **Divyang Self-Employment** | 70%+ disability, valid UDID, 10th pass | Self-employment ke liye equipment |
| **Divyang Pension** | 40%+ disability, valid UDID | ₹12,000/year (40–80%) ya ₹36,000/year (80%+), 2 installments mein |
| **Divyang Skill Development** | 70%+ disability, valid UDID, 10th pass | Skill training course |
| **Transgender Skill Development** | Transgender registration card + 10th pass | Skill training course |

**Zaruri rule:** Ek scheme ek baar, ~5 saal ke andar dobara nahi. Skill course: 1 saal baad re-apply ho sakta hai.

---

## 👤 PART A — Citizens ke liye

### A1. Shuru kaise karein
- Schemes dekhne ke liye login ki zarurat nahi — home page par hi dikhti hain.
- Apply karne ke liye hi login karo.
- Portal par "How It Works" section + FAQ available hai.

### A2. Registration & Login
1. Language chuno (English / Hindi / Marathi)
2. City: **Mumbai** chuno
3. Apna 10-digit mobile number daalo
4. Agar naye ho: Naam + Date of Birth daalo
5. Mobile par aaya 6-digit OTP daalo → Submit

> **Login:** Mobile number = Login ID. Password nahi, sirf OTP.
> OTP ~60 seconds tak valid rehta hai. Resend karein agar na aaye.
> Ek mobile number = ek account only.

### A3. Aadhaar Verification (eKYC)
- Aadhaar number daalo → Aadhaar-linked mobile par OTP aata hai → details auto-fill ho jaati hain
- Aadhaar sirf identity verify karne ke liye; securely encrypted rakha jaata hai
- **Mumbai ke bahar ka address ho to apply nahi hoga**
- Duplicate application Aadhaar se track hoti hai — ek baar apply karne ke baad dobara us scheme mein nahi

> **UAT Note:** Abhi live Aadhaar check on nahi hai. Production mein mandatory hoga.

### A4. Eligibility Check
- Aadhaar verify hone ke baad portal sirf wahi schemes dikhata hai jo aap ke liye eligible hain
- "Not Eligible" aaye to reason check karo (ration card category, disability %, ya pehle benefit le chuke ho)
- Galti lage to Planning Department ya Ward Office se contact karo

### A5. Form Bharna
Form mein ye sections hote hain:
- Scheme-specific details (machine, course, UDID, ration card)
- Education details (qualification, year, board, percentage)
- Demographic details (Ward/Prabhag, Sub-Ward, religion, caste)
- Bank details (account number, IFSC, MICR — benefit yahan aata hai)
- Employment details
- Document upload + Self-Declaration → Review → Submit

> **Draft save nahi hota** — ek hi baar mein pura form bhar ke submit karna hai. Sab documents pehle se ready rakhein.

> **Deadline hoti hai** — scheme ka application window band hone ke baad submit nahi hoga.

### A6. Documents ki Zarurat
- UDID / Disability certificate
- Ration card
- 10th pass certificate
- Bank passbook
- Domicile, Income, Voter ID, PAN (jahan manga ho)
- **Self-Declaration** (Divyang Pension ke liye download, sign, aur upload karo)
- **Living Certificate** — Divyang Pension ke har installment ke liye BMC office mein jama karo

> File blurry ho to warning aata hai. Phir bhi proceed ho sakta hai, par clear scan behtar hai.

### A7. Fees / Contribution
- Kuch schemes mein chota beneficiary contribution hota hai (machine ya course cost ka hissa)
- Divyang Pension mein contribution "not applicable" hota hai
- Skill courses: BMC ₹20,000 tak deta hai; baaki applicant bharta hai

### A8. Submit karne ke baad
- Application number milta hai + SMS (aur email agar di ho)
- "My Applications" mein status track karo
- Status ka matlab (Appendix B dekho)
- **Submit ke baad edit nahi hoga**
- Physical verification SMS/email se ~15 din baad inform hoti hai

> **Divyang Self-Employment important:** Machine decline karo to 5 saal ke liye ineligible ho sakte ho — soch samajh ke chuno.

### A9. Common Problems (Citizens)
| Problem | Solution |
|---|---|
| Kuch labels Marathi mein hain | By design hai; page refresh karo agar menu stuck lage |
| Form submit nahi ho raha | Mandatory fields highlight hote hain — scroll up karke fill karo |
| Internet gaya form bharate waqt | Draft save nahi hota, form dobara bharna padega |
| Address step par ruk gaya | Aadhaar address Mumbai limits ke bahar hai, apply nahi ho sakta |
| Help chahiye | Portal ka "Contact Us" use karo ya Ward Office / Planning Dept. contact karo |

---

## 🏢 PART B — BMC Employees ke liye

### B1. Employee Portal Login
1. Portal link browser mein kholein
2. Language chunein
3. User ID + Password dalein
4. City: Mumbai → Continue

> Password: 8–24 characters, alphanumeric, 1 uppercase + 1 special character (case-sensitive)
> Production mein HRMS User ID + Password se login hoga.

### B2. Roles — Kaun Kya Kar Sakta Hai

| Role | System Name | Officer | Kya Kar Sakta Hai |
|---|---|---|---|
| **Verifier** | APP VERIFIER | Ward-level CDO | Applications open karo, documents check karo, verify/reject karo (single ya bulk) |
| **Verifier + Randomizer** | APP VERIFIER RANDOMIZER | Ward-level CDO | Verifier ke sab kaam + randomization |
| **Randomizer** | APP RANDOMIZER | Designated officer | Verified + cross-verified applications ka random draw |
| **Cross Verifier** | (employee login) | Chief CDO (Head Office) | Ward CDO ke baad second check |
| **Approver** | APP APPROVER | Director (Planning) | Final approval → citizen ko notification |
| **Planning Admin** | SUPERUSER | BMC Head Office | Full access + master data manage |

**Application ka flow:**
> Citizen Submit → Verifier (Ward CDO) → Cross Verifier (Chief CDO) → Randomizer (agar applicants > machines/seats) → Approver (Director Planning) → Citizen Notified

### B3. Applications Verify Karna
1. Social Welfare module → "Verify Applications" kholein
2. Scheme Head + Scheme (aur machine) chunein
3. Search karein
4. Applicant ka naam click karein
5. Details + documents review karein
6. Remark dalein → **Verify** ya **Reject** (reason ke saath)

> **Bulk Verify:** Select All → "Verify All" — irreversible hai, confirm karke hi karo.
> Verify hone ke baad application edit nahi ho sakti.

### B4. Cross-Verification
- Chief CDO karta hai
- Cross Verification mein jaao → scheme + machine chunein → status "Verified" set karo → Search → review + remark → Verify ya Reject

### B5. Randomization
**Kab chalta hai:** Tab jab verified + cross-verified applicants > available machines/seats hoon, aur:
- Application window band ho chuki ho
- Sab applications verify ho chuki hoon
- Cross-verification complete ho

**Kaise:** Randomize Application → Scheme Head + type + details → number daalo → "Randomize Select" click karo

> Pehle Sub-Ward level par, phir Ward level par run hota hai. List machines ki count se zyada kabhi nahi hoti.

### B6. Approval
1. Approve Application kholein
2. Scheme Head + type + machine chunein
3. Search → randomized/verified list load
4. Applications chunein (ya select-all)
5. Approval remark dalein
6. **Approve** ya **Approve All** click karo

> Approve hote hi citizen ko SMS/email notification jaata hai.

### B7. Master Data (Admins only)
Sirf Planning Admin (SUPERUSER) manage kar sakta hai:

**Available masters:**
- Ward, Electoral Ward, Religion, Caste Category
- Bank, Course, Qualification, Sector
- Scheme, Machine, Event, Employee

> Sub-Ward → Ward se map hota hai | IFSC/MICR → Bank Branch se | Course → Sector se

### B8. Reports
| Report Type | Details |
|---|---|
| Ward-wise summary | Submitted, Verified, Randomized, Approved counts |
| Scheme-wise report | Per scheme application count |
| Course-wise report | Course ke hisab se |
| Gender-wise report | Gender breakdown |

> Export: **Excel** ya **PDF** mein download kar sakte ho.

### B9. Common Problems (Employees)
| Problem | Solution |
|---|---|
| "Access Denied" dikhta hai | Aapke role mein ye action nahi — admin se HRMS role check karwao |
| Search mein applications nahi aatein | Scheme Head, Scheme, status check karo; ward/stage sahi hona chahiye |
| Randomization nahi chal raha | Application window closed ho, sab verify ho, cross-verification complete ho, aur Randomizer role ho |
| Bulk action confirm maanga | Verify-All / Approve-All irreversible hai — selection sahi check karke proceed karo |
| Login nahi ho raha | Password case-sensitive hai (8–24 chars, uppercase + special char); na ho to admin se reset karwao |

---

## 📋 Appendix A — Scheme Eligibility Matrix

| Scheme | Zaruri Eligibility |
|---|---|
| **Sabhi Schemes** | BMC (Mumbai) limits mein rehna zaroori — Aadhaar address se verify |
| **Women Empowerment** | Mahila / eligible transgender; Yellow ya Orange ration card |
| **Divyang Self-Employment** | Valid UDID; >70% disability; 10th pass |
| **Divyang Pension** | Valid UDID; 40–80% = ₹12,000/year; 80%+ = ₹36,000/year; har installment ke liye living certificate |
| **Women Skill Development** | Yellow ya Orange ration card; 10th pass; BMC ₹20,000 tak deta hai |
| **Divyang Skill Development** | Valid UDID; >70% disability; 10th pass |
| **Transgender Skill Development** | Transgender registration card; 10th pass |
| **Re-application** | ~5 saal baad (Aadhaar/UDID se track); skill course: 1 saal baad |

---

## 📊 Appendix B — Application Status ka Matlab

| Status | Matlab |
|---|---|
| **Submitted** | Application receive ho gayi, number mil gaya |
| **Pending (for verification)** | CDO ke review ka wait hai |
| **Verified** | Ward CDO ne check karke verify kar diya |
| **Cross-Verified** | Chief CDO ne second check kar diya |
| **Randomized / Selected** | Fair random draw mein select hua |
| **Not Selected** | Random draw mein select nahi hua is round mein |
| **Approved** | Director (Planning) ne final approval de di — notification milegi |
| **Rejected** | Approve nahi hua; reason remark aur notification mein hoga |

---

## 📱 Appendix C — Notification Messages

Citizens ko SMS + email (aur WhatsApp jahan enabled ho) milta hai:

| Stage | Message Format |
|---|---|
| Submission | "Dear `<applicant>`, your application under `<scheme>` for `<machine>` with application no. `<number>` has been submitted successfully." |
| Verification | "...has been verified successfully." |
| Rejection | "...has been rejected due to `<reason>`." |
| Approval | "...has been approved." |

---

## 📖 Appendix D — Glossary

| Term | Matlab |
|---|---|
| **BMC / MCGM** | Brihanmumbai Municipal Corporation |
| **UPYOG** | Urban Platform for delivery of Online Governance |
| **CDO** | Community Development Officer (ward-level verifier) |
| **eKYC** | Electronic Know Your Customer (Aadhaar-based identity verification) |
| **UIDAI** | Aadhaar issue karne wali authority |
| **UDID** | Unique Disability ID |
| **HRMS** | Human Resource Management System (employees ke logins/roles) |
| **OTP** | One-Time Password (6-digit, mobile par aata hai) |
| **IFSC / MICR** | Bank branch codes (benefit payment ke liye) |
| **NSQF / NQR** | Skill course classification |
| **Prabhag** | Ward (Marathi mein) |
| **Taluka** | District (Marathi mein) |

---

## 📞 Appendix E — Support & Escalation

- **Citizens:** Portal ka "Contact Us" use karo, ya BMC Planning Department / Ward Office contact karo
- **Employees:** Role/login/master-data issues ke liye apne administrator se contact karo
- **UAT mein bug mile:** Tattva Foundation project team ko screenshot + application number ke saath report karo

---

*Document source: BMC_Planning_FAQ.pdf | Tattva Foundation*
