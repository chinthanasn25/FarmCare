package com.farming;

import com.farming.entity.Crop;
import com.farming.entity.PlantScanRecord;
import com.farming.repository.VoiceConversationRepository;
import com.farming.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FarmCareExtensionsTest {

    @Mock
    private CropService cropService;
    @Mock
    private PestService pestService;
    @Mock
    private AdvisoryService advisoryService;
    @Mock
    private OrganicSolutionService organicService;
    @Mock
    private AwarenessArticleService articleService;
    @Mock
    private VoiceConversationRepository conversationRepository;
    @Mock
    private com.farming.repository.PlantScanRepository plantScanRepository;

    @Test
    void plantDoctorFailsClearlyWhenApiKeyMissing() {
        AiGatewayClient unconfiguredClient = new AiGatewayClient("gemini", "", "gemini-2.5-flash", "", new ObjectMapper());
        PlantDoctorServiceImpl service = new PlantDoctorServiceImpl(
                unconfiguredClient, plantScanRepository, advisoryService, organicService);

        byte[] fakeJpg = new byte[]{1, 2, 3, 4};
        assertThrows(AiConfigurationException.class,
                () -> service.analyzeImage(fakeJpg, "image/jpeg", null));
    }

    @Test
    void plantDoctorRejectsUnsupportedFileType() {
        AiGatewayClient unconfiguredClient = new AiGatewayClient("gemini", "dummy-key", "gemini-2.5-flash", "", new ObjectMapper());
        PlantDoctorServiceImpl service = new PlantDoctorServiceImpl(
                unconfiguredClient, plantScanRepository, advisoryService, organicService);

        assertThrows(IllegalArgumentException.class,
                () -> service.analyzeImage(new byte[]{1, 2, 3}, "application/pdf", null));
    }

    @Test
    void agriVoiceNavigatesAndRequiresConfirmationForSensitiveActions() {
        AiGatewayClient unconfiguredClient = new AiGatewayClient("gemini", "", "gemini-2.5-flash", "", new ObjectMapper());
        Crop tomato = new Crop();
        tomato.setName("Tomato");
        when(cropService.findAll()).thenReturn(List.of(tomato));

        AgriVoiceServiceImpl voiceService = new AgriVoiceServiceImpl(
                unconfiguredClient, cropService, pestService, advisoryService,
                organicService, articleService, conversationRepository);
        AgriVoiceSessionState state = new AgriVoiceSessionState();

        AgriVoiceService.VoiceReply navReply = voiceService.handleMessage("Find tomato pests", "en-IN", null, state);
        assertEquals("pests?crop=Tomato", navReply.navigationTarget());

        AgriVoiceService.VoiceReply confirmPrompt = voiceService.handleMessage("Clear conversation", "en-IN", null, state);
        assertNotNull(state.getPendingSensitiveAction());
        assertFalse(confirmPrompt.executedSensitiveAction());

        AgriVoiceService.VoiceReply confirmed = voiceService.handleMessage("Yes", "en-IN", null, state);
        assertTrue(confirmed.executedSensitiveAction());
        assertNull(state.getPendingSensitiveAction());
    }

    @Test
    void pdfServiceGeneratesValidPdfHeader() {
        ScanReportPdfService pdfService = new ScanReportPdfService();
        PlantScanRecord scan = new PlantScanRecord();
        scan.setDetectedCrop("Tomato");
        scan.setHealthStatus("Potentially Affected");
        scan.setSuspectedCondition("Early leaf spotting (suspected)");
        scan.setSymptomsDetected("Concentric dark spots on lower leaves");
        scan.setCreatedAt(LocalDateTime.now());

        byte[] pdf = pdfService.generatePdf(scan, null);
        assertTrue(pdf.length > 100);
        String header = new String(pdf, 0, 5, StandardCharsets.US_ASCII);
        assertEquals("%PDF-", header);
    }
}
