package digit.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import digit.sap.SapIntegrationService;
import digit.web.models.DeEnquiry;
import digit.web.models.DeEnquiryRequest;

/** Creating a Department Enquiry reports it to SAP, and a SAP problem never stops the creation. */
class DeEnquirySapHookTest {

    private DeEnquiryRequest request() {
        DeEnquiryRequest.ActionComment comment = DeEnquiryRequest.ActionComment.builder().action("INITIATE_FFDE").build();
        return DeEnquiryRequest.builder().deEnquiry(DeEnquiry.builder().deEnqCode("DE-1").build())
                .data(DeEnquiryRequest.RequestData.builder().actionComment(comment).build()).build();
    }

    @Test
    void theCreatedEnquiryIsPassedToSapWithItsAction() {
        DeEnquiryService service = new DeEnquiryService();
        SapIntegrationService sap = mock(SapIntegrationService.class);
        ReflectionTestUtils.setField(service, "sapIntegrationService", sap);
        DeEnquiryRequest request = request();

        ReflectionTestUtils.invokeMethod(service, "sapDeInitiate", request);

        verify(sap).publishDeInitiate(eq("INITIATE_FFDE"), eq(request.getDeEnquiry()));
    }

    @Test
    void aSapProblemOrNoSapServiceDoesNotStopTheCreation() {
        DeEnquiryService service = new DeEnquiryService();
        ReflectionTestUtils.invokeMethod(service, "sapDeInitiate", request());

        SapIntegrationService sap = mock(SapIntegrationService.class);
        doThrow(new IllegalStateException("boom")).when(sap).publishDeInitiate(any(), any());
        ReflectionTestUtils.setField(service, "sapIntegrationService", sap);
        ReflectionTestUtils.invokeMethod(service, "sapDeInitiate", request());
    }
}
