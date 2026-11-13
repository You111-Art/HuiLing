package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
public class IndustryController {
    private final JdbcTemplate jdbc;
    private final JwtUtil jwt;
    private final AdminUserRepository admins;
    private static final String SELECT = "SELECT id,kind,title,details,location,phone,work_date AS workDate,state,dispatch_note AS dispatchNote FROM industry_entry ";

    @Data
    public static class Entry {
        @NotBlank @Pattern(regexp="供应|求购|农技指导|农机调度|企业品牌") private String kind;
        @NotBlank @Size(max=120) private String title;
        @NotBlank @Size(max=4000) private String details;
        @NotNull @Size(max=120) private String location;
        @NotNull @Pattern(regexp="[0-9+() -]{5,25}|") private String phone;
        private LocalDate workDate;
    }

    @GetMapping("/home/industry")
    public ApiResponse<?> published() {
        return ApiResponse.success(jdbc.queryForList(SELECT + "WHERE kind <> '农机调度' ORDER BY id DESC"));
    }

    @GetMapping("/industry/machines")
    public ApiResponse<?> machines(@RequestAttribute("userId") Long owner) {
        return ApiResponse.success(jdbc.queryForList(SELECT + "WHERE kind='农机调度' AND owner_id=? ORDER BY id DESC", owner));
    }

    @PostMapping("/industry")
    public ApiResponse<?> submit(@Valid @RequestBody Entry e, @RequestAttribute("userId") Long owner) {
        if (!("供应".equals(e.kind) || "求购".equals(e.kind) || "农机调度".equals(e.kind))) {
            return ApiResponse.error("不支持的发布类型");
        }
        return insert(e, owner);
    }

    private ApiResponse<?> insert(Entry e, Long owner) {
        if (("农机调度".equals(e.kind) || "供应".equals(e.kind) || "求购".equals(e.kind))
                && (e.location.trim().isEmpty() || e.phone.trim().isEmpty())) return ApiResponse.error("请填写地点及联系电话");
        if ("农机调度".equals(e.kind) && (e.workDate == null || e.workDate.isBefore(LocalDate.now()))) {
            return ApiResponse.error("请选择今天或之后的作业日期");
        }
        jdbc.update("INSERT INTO industry_entry(kind,title,details,location,phone,work_date,owner_id) VALUES(?,?,?,?,?,?,?)",
            e.kind,e.title,e.details,e.location,e.phone,e.workDate,owner);
        return ApiResponse.success("提交成功");
    }

    private void admin(String token, Long id, boolean write) {
        if (!jwt.isAdminToken(token.substring(7)) || !admins.findById(id).filter(a ->
            a.getStatus() == AdminUser.Status.ACTIVE && (!write || a.getRole() != AdminUser.Role.READONLY)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping("/admin/industry")
    public ApiResponse<?> all(@RequestHeader("Authorization") String token,@RequestAttribute("userId") Long id) {
        admin(token,id,false);
        return ApiResponse.success(jdbc.queryForList(SELECT + "ORDER BY id DESC"));
    }

    @PostMapping("/admin/industry")
    public ApiResponse<?> create(@Valid @RequestBody Entry e,@RequestHeader("Authorization") String token,@RequestAttribute("userId") Long id) {
        admin(token,id,true);
        if ("农机调度".equals(e.kind)) return ApiResponse.error("请选择用户提交的作业申请进行调度");
        return insert(e,null);
    }

    @PutMapping("/admin/industry/{entryId}")
    public ApiResponse<?> edit(@PathVariable long entryId,@Valid @RequestBody Entry e,@RequestHeader("Authorization") String token,@RequestAttribute("userId") Long id) {
        admin(token,id,true);
        if (("供应".equals(e.kind) || "求购".equals(e.kind)) && (e.location.trim().isEmpty() || e.phone.trim().isEmpty())) return ApiResponse.error("请填写地点及联系电话");
        int n = jdbc.update("UPDATE industry_entry SET title=?,details=?,location=?,phone=? WHERE id=? AND kind=? AND kind <> '农机调度'",
            e.title,e.details,e.location,e.phone,entryId,e.kind);
        return result(n);
    }

    @Data
    public static class Dispatch {
        @NotBlank @Size(max=250) private String note;
        @NotBlank @Pattern(regexp="已派单|已完成") private String state;
    }
    @PutMapping("/admin/industry/{entryId}/dispatch")
    public ApiResponse<?> dispatch(@PathVariable long entryId,@Valid @RequestBody Dispatch d,@RequestHeader("Authorization") String token,@RequestAttribute("userId") Long id) {
        admin(token,id,true);
        return result(jdbc.update("UPDATE industry_entry SET state=?,dispatch_note=? WHERE id=? AND kind='农机调度' AND state=?",
            d.state,d.note,entryId,"已派单".equals(d.state) ? "待调度" : "已派单"));
    }

    @DeleteMapping("/admin/industry/{entryId}")
    public ApiResponse<?> remove(@PathVariable long entryId,@RequestHeader("Authorization") String token,@RequestAttribute("userId") Long id) {
        admin(token,id,true);
        return result(jdbc.update("DELETE FROM industry_entry WHERE id=? AND kind <> '农机调度'",entryId));
    }

    private ApiResponse<?> result(int count) {
        return count == 1 ? ApiResponse.success("已保存") : ApiResponse.error("记录已变更，请刷新");
    }
}
