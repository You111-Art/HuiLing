package com.feibaodian.backend.controller;

import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:admin-todo-flow;MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.show-sql=false", "logging.level.root=WARN",
        "logging.level.com.feibaodian.backend=WARN", "logging.level.org.springframework.web=WARN",
        "logging.level.org.hibernate.SQL=WARN",
        "jwt.secret=admin-todo-flow-test-only-admin-todo-flow-test-only-admin-todo-flow-test-only"
})
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AdminTodoFlowTest {
    private static final String TODOS = "/admin/dashboard/todos";
    private static final String CLAIMS = "/admin/insurance/claims";

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired JwtUtil jwt;
    @Autowired AdminUserRepository admins;

    private AdminUser superAdmin;
    private String adminAuth;

    @BeforeAll
    void prepare() {
        superAdmin = createAdmin("13000000001", AdminUser.Role.SUPER_ADMIN, AdminUser.Status.ACTIVE);
        adminAuth = "Bearer " + jwt.generateAdminToken(superAdmin.getId());
    }

    @Test
    void submittedFeedbackAndOtherPendingWorkAppearInAuthorizedDashboard() throws Exception {
        createAdmin("13000000002", AdminUser.Role.ADMIN, AdminUser.Status.PENDING);
        AdminUser normalAdmin = createAdmin("13000000003", AdminUser.Role.ADMIN, AdminUser.Status.ACTIVE);
        jdbc.execute("CREATE TABLE investment_consultations (status VARCHAR(20))");
        jdbc.execute("CREATE TABLE industry_entry (kind VARCHAR(20), state VARCHAR(20))");
        jdbc.update("INSERT INTO investment_consultations VALUES ('PENDING'), ('REPLIED')");
        jdbc.update("INSERT INTO industry_entry VALUES ('农机调度','待调度'), ('农机调度','已派单'), ('供应','待调度')");
        jdbc.update("INSERT INTO children_assistance_applications " +
                "(user_id, application_no, child_name, guardian_name, guardian_phone, family_address, " +
                "program_type, situation_description, status, created_at, updated_at) VALUES " +
                "(1,'CA1','儿童','监护人','13000000004','地址','援助','说明','REVIEWING',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)");
        String userAuth = "Bearer " + jwt.generateToken(superAdmin.getId());

        mvc.perform(get(TODOS)).andExpect(status().isUnauthorized());
        mvc.perform(get(TODOS).header("Authorization", userAuth)).andExpect(status().isForbidden());
        String feedback = mvc.perform(post("/feedback").header("Authorization", userAuth)
                        .header("User-Id", superAdmin.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"feedbackType\":\"BUG\",\"content\":\"小程序反馈\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        Number feedbackId = JsonPath.read(feedback, "$.data.id");

        todos(adminAuth)
                .andExpect(jsonPath("$.data.counts.feedback").value(1))
                .andExpect(jsonPath("$.data.feedbackStatuses.PENDING").value(1))
                .andExpect(jsonPath("$.data.counts.children").value(1))
                .andExpect(jsonPath("$.data.counts.housekeeping").value(0))
                .andExpect(jsonPath("$.data.counts.investmentConsultations").value(1))
                .andExpect(jsonPath("$.data.counts.investmentArticles").value(nullValue()))
                .andExpect(jsonPath("$.data.counts.industryDispatch").value(1))
                .andExpect(jsonPath("$.data.counts.adminAccounts").value(1));
        todos("Bearer " + jwt.generateAdminToken(normalAdmin.getId()))
                .andExpect(jsonPath("$.data.counts.adminAccounts").doesNotHaveJsonPath());
        mvc.perform(get("/children-assistance/admin/pending-review").header("Authorization", adminAuth))
                .andExpect(jsonPath("$.data.totalElements").value(1));
        mvc.perform(get("/feedback/admin/pending").header("Authorization", adminAuth))
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mvc.perform(post("/feedback/{id}/process", feedbackId).header("Authorization", adminAuth)
                        .param("adminReply", "已收到"))
                .andExpect(jsonPath("$.data.status").value("PROCESSING"));
        todos(adminAuth).andExpect(jsonPath("$.data.counts.feedback").value(1))
                .andExpect(jsonPath("$.data.feedbackStatuses.PROCESSING").value(1));
        mvc.perform(post("/feedback/{id}/resolve", feedbackId).header("Authorization", adminAuth)
                        .param("finalReply", "已解决"))
                .andExpect(jsonPath("$.data.status").value("RESOLVED"));
        todos(adminAuth).andExpect(jsonPath("$.data.counts.feedback").value(0))
                .andExpect(jsonPath("$.data.feedbackStatuses.RESOLVED").value(1));
    }

    @Test
    void pendingClaimListMatchesTheDashboardAndSupportsReviewWithoutAUserId() throws Exception {
        jdbc.update("INSERT INTO users (id, openid) VALUES (100, 'claim-user'), (101, 'other-claim-user')");
        jdbc.update("INSERT INTO insurance_products (id, name) VALUES (101, '测试保险')");
        jdbc.update("INSERT INTO insurance_policies " +
                "(id, product_id, user_id, policy_number, insured_name, sum_assured, premium, start_date, end_date) " +
                "VALUES (101,101,100,'POL1','投保人',1000,100,CURRENT_DATE,CURRENT_DATE), " +
                "(102,101,101,'POL2','投保人',1000,100,CURRENT_DATE,CURRENT_DATE)");
        jdbc.update("INSERT INTO insurance_claims (id, policy_id, claim_number, incident_date, status) VALUES " +
                "(101,101,'C1',CURRENT_DATE,'SUBMITTED'), (102,102,'C2',CURRENT_DATE,'UNDER_REVIEW'), " +
                "(103,101,'C3',CURRENT_DATE,'APPROVED')");

        todos(adminAuth).andExpect(jsonPath("$.data.counts.insurance").value(2));
        mvc.perform(get(CLAIMS).header("Authorization", "Bearer " + jwt.generateToken(100L)))
                .andExpect(status().isForbidden());
        mvc.perform(get(CLAIMS).header("Authorization", adminAuth).param("pending", "true").param("size", "1"))
                .andExpect(jsonPath("$.data.totalElements").value(2));
        mvc.perform(get(CLAIMS).header("Authorization", adminAuth).param("pending", "true").param("userId", "100"))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].policyId").value(101))
                .andExpect(jsonPath("$.data.content[0].userId").value(100));
        mvc.perform(put(CLAIMS + "/101/status").header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"auditNotes\":\"通过\",\"payoutAmount\":120}"))
                .andExpect(jsonPath("$.success").value(true));
        todos(adminAuth).andExpect(jsonPath("$.data.counts.insurance").value(1));
    }

    private ResultActions todos(String authorization) throws Exception {
        return mvc.perform(get(TODOS).header("Authorization", authorization)).andExpect(status().isOk());
    }

    private AdminUser createAdmin(String phone, AdminUser.Role role, AdminUser.Status status) {
        AdminUser admin = new AdminUser();
        admin.setPhone(phone);
        admin.setNickname("测试管理员");
        admin.setRole(role);
        admin.setStatus(status);
        return admins.save(admin);
    }
}
