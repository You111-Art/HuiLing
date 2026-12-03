package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.entity.SupplementBlock;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class InvestmentController {
    private static final SupplementBlock.JsonColumn SUPPLEMENT = new SupplementBlock.JsonColumn();
    private final JdbcTemplate jdbc;
    private final JwtUtil jwt;
    private final AdminUserRepository admins;

    @Data
    public static class Article {
        @NotBlank @Pattern(regexp = "招商政策|涉企事项|营商环境|人才招商") private String category;
        @NotBlank @Size(max = 200) private String title;
        @NotBlank @Size(max = 20000) private String content;
        private List<@NotNull SupplementBlock> supplement;
        @NotBlank @Size(max = 200) private String source;
        private LocalDate publishDate;
        @Size(max = 2000) @Pattern(regexp = "^$|https?://[^\\s]+") private String originalUrl;
    }
    @Data
    public static class Question {
        @NotBlank @Size(max = 2000) private String content;
    }
    @Data
    public static class Review {
        @NotBlank @Pattern(regexp = "PUBLISHED|REJECTED|OFFLINE") private String status;
        @NotBlank @Size(max = 1000) private String reason;
        @NotNull private Long version;
    }
    @Data
    public static class Reply {
        @NotBlank @Size(max = 4000) private String reply;
        @NotNull private Long version;
    }
    private AdminUser authorize(String token, Long id, boolean write) {
        if (!jwt.isAdminToken(token.substring(7))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "没有管理权限");
        }
        return admins.findById(id)
            .filter(a -> a.getStatus() == AdminUser.Status.ACTIVE && (!write || a.getRole() != AdminUser.Role.READONLY))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "没有管理权限"));
    }
    private ApiResponse<?> changed(int count) {
        return count == 1 ? ApiResponse.success("操作成功") : ApiResponse.error("记录已变化或不存在，请刷新后重试");
    }
    public record PageSettings(@NotNull @Size(max = 500) String bannerImage) {}

    @GetMapping("/home/investment/page-settings")
    public ApiResponse<PageSettings> getPageSettings() {
        String banner = jdbc.queryForList("SELECT banner_image FROM investment_page_settings WHERE id=1", String.class)
                .stream().findFirst().orElse("");
        return ApiResponse.success(new PageSettings(banner));
    }

    @PutMapping("/admin/investment/page-settings")
    public ApiResponse<Void> savePageSettings(@RequestHeader("Authorization") String token,
            @RequestAttribute("userId") Long userId, @Valid @RequestBody PageSettings settings) {
        authorize(token, userId, true);
        jdbc.update("INSERT INTO investment_page_settings (id,banner_image) VALUES (1,?) " +
                "ON DUPLICATE KEY UPDATE banner_image=VALUES(banner_image)", settings.bannerImage().trim());
        return ApiResponse.success("已保存", null);
    }

    @GetMapping("/home/investment")
    public ApiResponse<?> published(@RequestParam(defaultValue = "") String keyword, @RequestParam(defaultValue = "招商政策") String category) {
        return ApiResponse.success(articleRows("SELECT id,category,title,content,supplement,source,updated,publish_date AS publishDate,original_url AS originalUrl FROM investment_articles WHERE status='PUBLISHED' AND category=? AND (title LIKE ? OR content LIKE ?) ORDER BY updated DESC,id DESC", category, "%" + keyword + "%", "%" + keyword + "%"));
    }
    private List<Map<String, Object>> articleRows(String sql, Object... params) {
        List<Map<String, Object>> rows = jdbc.queryForList(sql, params);
        for (Map<String, Object> row : rows) {
            row.put("supplement", SUPPLEMENT.convertToEntityAttribute((String) row.get("supplement")));
        }
        return rows;
    }
    @GetMapping("/investment/consultations")
    public ApiResponse<?> mine(@RequestAttribute("userId") Long userId) {
        return ApiResponse.success(jdbc.queryForList("SELECT id,content,reply,status,created,replied_at FROM investment_consultations WHERE user_id=? ORDER BY id DESC", userId));
    }
    @PostMapping("/investment/consultations")
    public ApiResponse<?> ask(@RequestAttribute("userId") Long userId, @Valid @RequestBody Question q) {
        jdbc.update("INSERT INTO investment_consultations(user_id,content) VALUES (?,?)", userId, q.content.trim());
        return ApiResponse.success("咨询已提交");
    }
    @GetMapping("/admin/investment/articles")
    public ApiResponse<?> articles(@RequestHeader("Authorization") String token, @RequestAttribute("userId") Long userId) {
        authorize(token, userId, false);
        return ApiResponse.success(articleRows("SELECT *,publish_date AS publishDate,original_url AS originalUrl FROM investment_articles ORDER BY id DESC"));
    }
    @PostMapping("/admin/investment/articles")
    public ApiResponse<?> create(@RequestHeader("Authorization") String token, @RequestAttribute("userId") Long userId, @Valid @RequestBody Article a) {
        authorize(token, userId, true);
        jdbc.update("INSERT INTO investment_articles(category,title,content,source,created_by,publish_date,original_url,supplement) VALUES (?,?,?,?,?,?,?,?)", a.category,a.title.trim(),a.content.trim(),a.source.trim(),userId,a.publishDate,a.originalUrl,SUPPLEMENT.convertToDatabaseColumn(a.supplement));
        return ApiResponse.success("已提交审核");
    }
    @PutMapping("/admin/investment/articles/{id}")
    public ApiResponse<?> edit(@PathVariable Long id, @RequestParam Long version, @RequestHeader("Authorization") String token, @RequestAttribute("userId") Long userId, @Valid @RequestBody Article a) {
        AdminUser editor = authorize(token, userId, true);
        String reviewUpdate = editor.getRole() == AdminUser.Role.SUPER_ADMIN
            ? "" : "status='PENDING',reason=NULL,reviewed_by=NULL,";
        return changed(jdbc.update("UPDATE investment_articles SET category=?,title=?,content=?,source=?,publish_date=?,original_url=?,supplement=COALESCE(?,supplement)," + reviewUpdate + "version=version+1 WHERE id=? AND version=?", a.category,a.title.trim(),a.content.trim(),a.source.trim(),a.publishDate,a.originalUrl,SUPPLEMENT.convertToDatabaseColumn(a.supplement),id,version));
    }
    @PostMapping("/admin/investment/articles/{id}/review")
    public ApiResponse<?> review(@PathVariable Long id, @RequestHeader("Authorization") String token, @RequestAttribute("userId") Long userId, @Valid @RequestBody Review r) {
        authorize(token, userId, true);
        String previous = "OFFLINE".equals(r.status) ? "PUBLISHED" : "PENDING";
        return changed(jdbc.update("UPDATE investment_articles SET status=?,reason=?,reviewed_by=?,version=version+1 WHERE id=? AND version=? AND status=?",r.status,r.reason.trim(),userId,id,r.version,previous));
    }
    @GetMapping("/admin/investment/consultations")
    public ApiResponse<?> questions(@RequestHeader("Authorization") String token, @RequestAttribute("userId") Long userId) {
        authorize(token, userId, false);
        return ApiResponse.success(jdbc.queryForList("SELECT * FROM investment_consultations ORDER BY id DESC"));
    }
    @PostMapping("/admin/investment/consultations/{id}/reply")
    @Transactional
    public ApiResponse<?> reply(@PathVariable Long id, @RequestHeader("Authorization") String token, @RequestAttribute("userId") Long userId, @Valid @RequestBody Reply r) {
        authorize(token,userId,true);
        int count = jdbc.update("UPDATE investment_consultations SET reply=?,status='REPLIED',replied_by=?,replied_at=CURRENT_TIMESTAMP,version=version+1 WHERE id=? AND version=?",r.reply.trim(),userId,id,r.version);
        if (count == 1) {
            jdbc.update("INSERT INTO notifications(user_id,event_id,business_id,title,content,created_at) SELECT user_id,?,?,?,reply,CURRENT_TIMESTAMP FROM investment_consultations WHERE id=?",
                "investment-consultation-reply:" + id + ":" + r.version,
                "investment-consultation:" + id, "您的咨询已收到回复", id);
        }
        return changed(count);
    }
}
