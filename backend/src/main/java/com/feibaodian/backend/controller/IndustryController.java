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
    private static final String SELECT = "SELECT id,kind,title,COALESCE(NULLIF(TRIM(summary),''),LEFT(TRIM(details),80)) AS summary,summary AS customSummary,details,location,phone,image_url AS imageUrl,work_date AS workDate,state,dispatch_note AS dispatchNote FROM industry_entry ";

    @Data
    public static class Entry {
        @NotBlank @Pattern(regexp="供应|求购|农技指导|农机调度|企业品牌") private String kind;
        @NotBlank @Size(max=120) private String title;
        @Size(max=160) private String summary;
        @NotBlank @Size(max=4000) private String details;
        @NotNull @Size(max=120) private String location;
        @NotNull @Pattern(regexp="[0-9+() -]{5,25}|") private String phone;
        @Size(max=512) private String imageUrl;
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
        jdbc.update("INSERT INTO industry_entry(kind,title,summary,details,location,phone,work_date,owner_id,image_url) VALUES(?,?,?,?,?,?,?,?,?)",
            e.kind,e.title,e.summary,e.details,e.location,e.phone,e.workDate,owner,"企业品牌".equals(e.kind) ? e.imageUrl : null);
        return ApiResponse.success("提交成功");
    }

    private void admin(String token, Long id, boolean write) {
        if (!jwt.isAdminToken(token.substring(7)) || !admins.findById(id).filter(a ->
            a.getStatus() == AdminUser.Status.ACTIVE && (!write || a.getRole() != AdminUser.Role.READONLY)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    @Data
    public static class Machine {
        @NotBlank @Size(max=120) private String name;
        @NotBlank @Size(max=120) private String organization;
        @NotBlank @Size(max=250) private String serviceArea;
        @NotBlank @Size(max=2000) private String mainTasks;
        @NotBlank @Pattern(regexp="空闲|占用中") private String availability;
        @Min(0) private long version;
    }

    @Data
    @lombok.EqualsAndHashCode(callSuper=true)
    public static class MachineRecord extends Machine {
        private long id;
    }

    @GetMapping("/admin/industry/machines")
    public ApiResponse<?> inventory(@RequestHeader("Authorization") String token, @RequestAttribute("userId") Long id) {
        admin(token,id,false);
        return machineInventory();
    }

    @GetMapping("/home/industry/machines")
    public ApiResponse<?> machineInventory() {
        return ApiResponse.success(jdbc.query("SELECT id,name,organization,service_area," +
            "main_tasks,availability,version FROM industry_machine ORDER BY id DESC",
            org.springframework.jdbc.core.BeanPropertyRowMapper.newInstance(MachineRecord.class)));
    }

    @PostMapping("/admin/industry/machines")
    public ApiResponse<?> addMachine(@Valid @RequestBody Machine m, @RequestHeader("Authorization") String token,
                                    @RequestAttribute("userId") Long id) {
        admin(token,id,true);
        return result(jdbc.update("INSERT INTO industry_machine(name,organization,service_area,main_tasks,availability) VALUES(?,?,?,?,?)",
            m.name.trim(),m.organization.trim(),m.serviceArea.trim(),m.mainTasks.trim(),m.availability));
    }

    @PutMapping("/admin/industry/machines/{machineId}")
    public ApiResponse<?> updateMachine(@PathVariable long machineId, @Valid @RequestBody Machine m,
                                       @RequestHeader("Authorization") String token, @RequestAttribute("userId") Long id) {
        admin(token,id,true);
        return result(jdbc.update("UPDATE industry_machine SET name=?,organization=?,service_area=?,main_tasks=?,availability=?," +
            "version=version+1 WHERE id=? AND version=?",m.name.trim(),m.organization.trim(),m.serviceArea.trim(),
            m.mainTasks.trim(),m.availability,machineId,m.version));
    }

    @DeleteMapping("/admin/industry/machines/{machineId}")
    public ApiResponse<?> deleteMachine(@PathVariable long machineId, @RequestParam long version,
                                       @RequestHeader("Authorization") String token, @RequestAttribute("userId") Long id) {
        admin(token,id,true);
        return result(jdbc.update("DELETE FROM industry_machine WHERE id=? AND version=?", machineId, version));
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
        int n = jdbc.update("UPDATE industry_entry SET title=?,summary=?,details=?,location=?,phone=?,image_url=COALESCE(?,image_url) WHERE id=? AND kind=? AND kind <> '农机调度'",
            e.title,e.summary,e.details,e.location,e.phone,"企业品牌".equals(e.kind) ? e.imageUrl : null,entryId,e.kind);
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
