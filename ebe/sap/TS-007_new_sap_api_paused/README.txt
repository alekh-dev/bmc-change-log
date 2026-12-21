RESTORED on 2026-10-26: this code was applied again to the BMC working tree. This folder is only a copy.

Paused on 2026-10-26: the code for the new SAP API (Department Enquiry / Initiate record, 8 fields) was taken out of the BMC working tree
until the DE save problem (persister not writing) is fixed and the first test is done.

To bring it back (from the BMC repo folder, branch alekhdev):
  git apply /home/tattva/Documents/change-log/TS-007_new_sap_api_paused/sap_new_api.patch
  cp /home/tattva/Documents/change-log/TS-007_new_sap_api_paused/DeEnquirySapHookTest.java ebinder-v1/src/test/java/digit/service/

What it contains: event DE_INITIATE with the fields DeeqCode, PreqCode, SanctionNo, SanctionDate, ChargeType (name), OrderType, EmpcaType, EnqSub;
the hook in DeEnquiryService.createDe; setting sap.integration.send-event-types; new URL r3appdev.sap.mcgm.gov.in; entity set ZDEPT_ENQU_ENT_TYPSet; date format dd.MM.yyyy.
Tests: 26 passed before it was taken out. It was never committed or pushed.
