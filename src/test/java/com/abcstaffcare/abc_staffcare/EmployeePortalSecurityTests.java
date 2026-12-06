package com.abcstaffcare.abc_staffcare;

import com.abcstaffcare.abc_staffcare.entity.Announcement;
import com.abcstaffcare.abc_staffcare.entity.Employee;
import com.abcstaffcare.abc_staffcare.config.InitialEmployeeInitializer;
import com.abcstaffcare.abc_staffcare.repository.AnnouncementRepository;
import com.abcstaffcare.abc_staffcare.repository.DepartmentRepository;
import com.abcstaffcare.abc_staffcare.repository.DocumentRecordRepository;
import com.abcstaffcare.abc_staffcare.repository.EmployeeRepository;
import com.abcstaffcare.abc_staffcare.service.RagAnswerService;
import com.abcstaffcare.abc_staffcare.service.RagRetrievalService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.DefaultApplicationArguments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:staffcare;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.ai.openai.api-key=test-key"
})
@AutoConfigureMockMvc
class EmployeePortalSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DocumentRecordRepository documentRecordRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private RagAnswerService ragAnswerService;

    private Employee employee;
    private Employee admin;
    private Employee inactiveEmployee;

    @BeforeEach
    void setUp() {
        documentRecordRepository.deleteAll();
        announcementRepository.deleteAll();
        employeeRepository.deleteAll();

        employee = saveEmployee("EMP-100", "Alex Employee", "alex@hospital.test",
                Employee.Role.EMPLOYEE, Employee.AccountStatus.ACTIVE);
        admin = saveEmployee("ADM-100", "Hospital Admin", "admin@hospital.test",
                Employee.Role.ADMIN, Employee.AccountStatus.ACTIVE);
        inactiveEmployee = saveEmployee("EMP-200", "Inactive Employee", "inactive@hospital.test",
                Employee.Role.EMPLOYEE, Employee.AccountStatus.DEACTIVATED);
    }

    @Test
    void employeeCanLogInAndSeeOnlyTheirProfileData() throws Exception {
        MvcResult login = login(employee.getEmail(), "CorrectHorseBattery9");
        MockHttpSession session = sessionFrom(login);

        mockMvc.perform(get("/employee/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Alex Employee")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("EMP-100")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(employee.getPasswordHash()))));

        mockMvc.perform(get("/employee/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("alex@hospital.test")));
    }

    @Test
    void wrongPasswordAndInactiveEmployeeCannotLogIn() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", employee.getEmail())
                        .param("password", "incorrect"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", inactiveEmployee.getEmail())
                        .param("password", "CorrectHorseBattery9"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void unauthenticatedAndAdminUsersCannotAccessEmployeePages() throws Exception {
        mockMvc.perform(get("/employee/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        MvcResult adminLogin = login(admin.getEmail(), "CorrectHorseBattery9");
        mockMvc.perform(get("/employee/dashboard").session(sessionFrom(adminLogin)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied"));
    }

    @Test
    void deactivationInvalidatesAnExistingEmployeeSession() throws Exception {
        MockHttpSession session = sessionFrom(login(employee.getEmail(), "CorrectHorseBattery9"));
        employee.setAccountStatus(Employee.AccountStatus.DEACTIVATED);
        employeeRepository.saveAndFlush(employee);

        mockMvc.perform(get("/employee/dashboard").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?disabled"));
    }

    @Test
    void postLogoutInvalidatesTheSession() throws Exception {
        MockHttpSession session = sessionFrom(login(employee.getEmail(), "CorrectHorseBattery9"));

        mockMvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        mockMvc.perform(get("/employee/dashboard").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void employeeSeesOnlyActiveAnnouncements() throws Exception {
        Announcement active = announcement("Clinical operations update", true, employee);
        Announcement inactive = announcement("Archived update", false, employee);
        announcementRepository.saveAll(List.of(active, inactive));
        MockHttpSession session = sessionFrom(login(employee.getEmail(), "CorrectHorseBattery9"));

        mockMvc.perform(get("/employee/announcements").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Clinical operations update")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Archived update"))));
    }

    @Test
    void authenticatedEmployeeCanUseExistingChatApiResponseContract() throws Exception {
        when(ragAnswerService.generateAnswer("Where is the policy?"))
                .thenReturn(Map.of(
                        "answer", "Refer to the employee policy.",
                        "sources", List.of(Map.of("filename", "employee-policy.pdf", "chunk", 2))
                ));
        MockHttpSession session = sessionFrom(login(employee.getEmail(), "CorrectHorseBattery9"));

        mockMvc.perform(post("/api/chat/ask")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"Where is the policy?\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "question": "Where is the policy?",
                          "answer": "Refer to the employee policy.",
                          "sources": [{"filename": "employee-policy.pdf", "chunk": 2}]
                        }
                        """));
    }

    @Test
    void policyAssistantPageRendersForEmployees() throws Exception {
        MockHttpSession session = sessionFrom(login(employee.getEmail(), "CorrectHorseBattery9"));

        mockMvc.perform(get("/employee/assistant").session(session))
                        .andExpect(status().isOk())
                        .andExpect(content().string(org.hamcrest.Matchers.containsString("Policy Assistant")))
                        .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"_csrf\"")));
    }

    @Test
    void ragServicePreservesTheMissingInformationFallback() {
        RagRetrievalService retrievalService = mock(RagRetrievalService.class);
        when(retrievalService.retrieveRelevantDocuments("unavailable question"))
                        .thenReturn(List.of());
        RagAnswerService service = new RagAnswerService(retrievalService, mock(ChatModel.class));

        Map<String, Object> response = service.generateAnswer("unavailable question");

        assertEquals(
                        "This information is not mentioned in the available hospital documents.",
                        response.get("answer"));
        assertEquals(List.of(), response.get("sources"));
    }

    @Test
    void chatApiRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/chat/ask")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"Where is the policy?\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void employeeCannotUploadDocuments() throws Exception {
        MockHttpSession session = sessionFrom(login(employee.getEmail(), "CorrectHorseBattery9"));
        MockMultipartFile upload = new MockMultipartFile(
                "file", "policy.pdf", "application/pdf", new byte[]{1, 2, 3});

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(upload)
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void initialEmployeeIsCreatedOnceWithEncodedPassword() throws Exception {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("STAFFCARE_INITIAL_EMPLOYEE_EMAIL", "bootstrap@hospital.test")
                .withProperty("STAFFCARE_INITIAL_EMPLOYEE_NUMBER", "EMP-BOOTSTRAP")
                .withProperty("STAFFCARE_INITIAL_EMPLOYEE_NAME", "Bootstrap Employee")
                .withProperty("STAFFCARE_INITIAL_EMPLOYEE_DESIGNATION", "Coordinator")
                .withProperty("STAFFCARE_INITIAL_EMPLOYEE_PASSWORD", "BootstrapPassword#204");
        InitialEmployeeInitializer initializer = new InitialEmployeeInitializer(
                environment, employeeRepository, departmentRepository, passwordEncoder);
        ApplicationArguments arguments = new DefaultApplicationArguments(new String[0]);

        initializer.run(arguments);
        initializer.run(arguments);

        Employee created = employeeRepository.findByEmailIgnoreCase("bootstrap@hospital.test")
                .orElseThrow();
        assertEquals(Employee.Role.EMPLOYEE, created.getRole());
        assertEquals(Employee.AccountStatus.ACTIVE, created.getAccountStatus());
        assertFalse(created.getPasswordHash().equals("BootstrapPassword#204"));
        assertTrue(passwordEncoder.matches("BootstrapPassword#204", created.getPasswordHash()));
        assertEquals(4, employeeRepository.count());
    }

    @Test
    void authenticatedChatRequestRequiresCsrf() throws Exception {
        MockHttpSession session = sessionFrom(login(employee.getEmail(), "CorrectHorseBattery9"));

        mockMvc.perform(post("/api/chat/ask")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"Where is the policy?\"}"))
                .andExpect(status().isForbidden());
    }

    private MvcResult login(String email, String password) throws Exception {
        return mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", email)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andReturn();
    }

    private MockHttpSession sessionFrom(MvcResult result) {
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        return session;
    }

    private Employee saveEmployee(
            String employeeNumber,
            String fullName,
            String email,
            Employee.Role role,
            Employee.AccountStatus status) {
        Employee saved = new Employee();
        saved.setEmployeeNumber(employeeNumber);
        saved.setFullName(fullName);
        saved.setEmail(email);
        saved.setPasswordHash(passwordEncoder.encode("CorrectHorseBattery9"));
        saved.setDesignation(role == Employee.Role.ADMIN ? "Administrator" : "Nurse");
        saved.setRole(role);
        saved.setAccountStatus(status);
        return employeeRepository.saveAndFlush(saved);
    }

    private Announcement announcement(String title, boolean active, Employee creator) {
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setDescription("Hospital update details.");
        announcement.setPublishedAt(LocalDateTime.now().minusDays(1));
        announcement.setActive(active);
        announcement.setCreatedBy(creator);
        return announcement;
    }
}
