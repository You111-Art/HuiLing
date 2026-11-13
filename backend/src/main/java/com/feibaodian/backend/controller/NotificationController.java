package com.feibaodian.backend.controller;
import com.feibaodian.backend.entity.Notification;
import com.feibaodian.backend.repository.*;
import com.feibaodian.backend.dto.ApiResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import javax.validation.Valid;
import javax.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
@RestController @RequiredArgsConstructor
public class NotificationController {
 private final NotificationRepository repository;
 private final UserRepository users;
 private final org.springframework.jdbc.core.JdbcTemplate jdbc;
 private void syncConsultationReplies(Long userId) {
  jdbc.update("INSERT IGNORE INTO notifications(user_id,event_id,business_id,title,content,created_at) SELECT c.user_id,CONCAT('investment-consultation-reply:',c.id,':',c.version-1),CONCAT('investment-consultation:',c.id),'您的咨询已收到回复',c.reply,COALESCE(c.replied_at,c.created) FROM investment_consultations c WHERE c.user_id=? AND c.status='REPLIED' AND c.reply IS NOT NULL AND NOT EXISTS (SELECT 1 FROM notifications n WHERE n.user_id=c.user_id AND n.business_id=CONCAT('investment-consultation:',c.id))", userId);
 }
 @GetMapping("/notifications/unread-count")
 public ApiResponse<?> unreadCount(@RequestAttribute Long userId) {
  syncConsultationReplies(userId);
  return ApiResponse.success(repository.countByUserIdAndReadAtIsNull(userId));
 }
 @Value("${notifications.callback-secret:}") private String secret;
 @GetMapping("/notifications")
 public ApiResponse<?> list(@RequestAttribute Long userId, @RequestParam(defaultValue="0") int page) {
  syncConsultationReplies(userId);
  return ApiResponse.success(repository.findByUserIdOrderByCreatedAtDescIdDesc(userId, PageRequest.of(Math.max(0,page),20)));
 }
 @GetMapping("/notifications/{id}")
 public ApiResponse<?> detail(@RequestAttribute Long userId,@PathVariable Long id) {
  return ApiResponse.success(repository.findByIdAndUserId(id,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
 }
 @Transactional @PutMapping("/notifications/{id}/read")
 public ApiResponse<?> read(@RequestAttribute Long userId,@PathVariable Long id) {
  if (!repository.findByIdAndUserId(id,userId).isPresent()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
  repository.markRead(id,userId);
  return ApiResponse.success(true);
 }
 @Data public static class Result {
  @NotNull @Positive private Long userId;
  @NotBlank @Size(max=128) private String eventId;
  @NotBlank @Size(max=128) private String businessId;
  @NotBlank @Size(max=200) private String title;
  @NotBlank @Size(max=4000) private String content;
 }
 @PostMapping("/integrations/handling-result")
 public ApiResponse<?> receive(@RequestHeader(value="X-Callback-Secret",defaultValue="") String provided,@Valid @RequestBody Result result) {
  if(secret.isEmpty() || !MessageDigest.isEqual(secret.getBytes(StandardCharsets.UTF_8),provided.getBytes(StandardCharsets.UTF_8))) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  if(!users.existsById(result.getUserId())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"?????");
  Notification n=new Notification(); n.setUserId(result.getUserId()); n.setEventId(result.getEventId()); n.setBusinessId(result.getBusinessId()); n.setTitle(result.getTitle()); n.setContent(result.getContent());
  try { repository.saveAndFlush(n); }
  catch(DataIntegrityViolationException e) { if(!repository.existsByEventId(result.getEventId())) throw e; }
  return ApiResponse.success(true);
 }
}
