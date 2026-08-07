package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.Warranty;
import com.example.projectmanagement.entity.WarrantyLog;
import com.example.projectmanagement.entity.WarrantyAttachment;
import com.example.projectmanagement.entity.RepairFlowConfig;
import com.example.projectmanagement.mapper.WarrantyMapper;
import com.example.projectmanagement.mapper.WarrantyLogMapper;
import com.example.projectmanagement.mapper.WarrantyAttachmentMapper;
import com.example.projectmanagement.mapper.UserMapper;
import com.example.projectmanagement.mapper.RepairFlowConfigMapper;
import com.example.projectmanagement.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/warranty")
public class WarrantyController {

    @Autowired
    private WarrantyMapper warrantyMapper;

    @Autowired
    private WarrantyLogMapper warrantyLogMapper;

    @Autowired
    private WarrantyAttachmentMapper warrantyAttachmentMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RepairFlowConfigMapper repairFlowConfigMapper;

    // ========== 提单（接单人创建工单） ==========
    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            String orderType = getStr(params, "orderType");
            String assignToUserId = getStr(params, "assignToUserId");

            if (assignToUserId == null || assignToUserId.isEmpty()) {
                response.put("code", 400);
                response.put("message", "必须选择一名维修人员");
                return response;
            }

            // 校验维修人员存在
            User repairUser = userMapper.selectById(Long.valueOf(assignToUserId));
            if (repairUser == null) {
                response.put("code", 400);
                response.put("message", "所选维修人员不存在");
                return response;
            }

            Warranty warranty = new Warranty();
            // 生成工单编号：WX + 年月日 + 4位序号
            warranty.setOrderNo(generateOrderNo());
            warranty.setOrderType(orderType != null ? orderType : "维修工单");
            warranty.setSerialNo(getStr(params, "serialNo"));
            warranty.setPlateNo(getStr(params, "plateNo"));
            warranty.setCustomerName(getStr(params, "customerName"));
            warranty.setContactPhone(getStr(params, "contactPhone"));
            warranty.setCustomerAddress(getStr(params, "customerAddress"));
            warranty.setFaultDescription(getStr(params, "faultDescription"));
            warranty.setStatus("待安装/维修");
            warranty.setCreateUserId(getLong(params, "createUserId"));
            warranty.setCreateUserName(getStr(params, "createUserName"));
            warranty.setAssignToUserId(Long.valueOf(assignToUserId));
            warranty.setAssignToUserName(repairUser.getRealName() != null ? repairUser.getRealName() : repairUser.getUsername());
            warranty.setAssignTime(LocalDateTime.now());
            warranty.setCreateTime(LocalDateTime.now());
            warranty.setUpdateTime(LocalDateTime.now());
            warranty.setDeleted(0);

            warrantyMapper.insert(warranty);

            // 记录操作日志
            addLog(warranty, "提单", "接单人[" + warranty.getCreateUserName() + "]创建工单，指派维修人员[" + warranty.getAssignToUserName() + "]，工单类型：" + warranty.getOrderType());

            response.put("code", 200);
            response.put("message", "工单创建成功");
            response.put("data", warranty);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "创建失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 获取工单列表 ==========
    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long repairUserId,
            @RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Warranty> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            if (orderType != null && !orderType.isEmpty()) {
                wrapper.eq("order_type", orderType);
            }
            if (status != null && !status.isEmpty()) {
                wrapper.eq("status", status);
            }
            if (startDate != null && !startDate.isEmpty()) {
                wrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                wrapper.le("create_time", endDate + " 23:59:59");
            }
            if (repairUserId != null) {
                // 检查是否是环节3人员（质检），如果是则不限制查看
                QueryWrapper<RepairFlowConfig> cfgWrapper = new QueryWrapper<>();
                cfgWrapper.eq("stage_order", 3);
                boolean isStage3 = false;
                List<RepairFlowConfig> stage3Configs = repairFlowConfigMapper.selectList(cfgWrapper);
                for (RepairFlowConfig cfg : stage3Configs) {
                    if (cfg.getUserIds() != null) {
                        String[] ids = cfg.getUserIds().split(",");
                        for (String id : ids) {
                            if (id.trim().equals(String.valueOf(repairUserId))) {
                                isStage3 = true;
                                break;
                            }
                        }
                    }
                    if (isStage3) break;
                }
                if (!isStage3) {
                    // 非管理员、非环节3：只能看到自己参与过的工单
                    wrapper.and(w -> w
                        .eq("create_user_id", repairUserId)
                        .or().eq("assign_to_user_id", repairUserId)
                        .or().exists(
                            "SELECT 1 FROM warranty_log WHERE warranty_log.warranty_id = warranty.id AND warranty_log.operator_user_id = " + repairUserId
                        )
                    );
                }
            }
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.and(w -> w.like("order_no", keyword)
                        .or().like("customer_name", keyword)
                        .or().like("serial_no", keyword)
                        .or().like("plate_no", keyword));
            }
            wrapper.orderByDesc("create_time");
            List<Warranty> list = warrantyMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 获取单个工单详情 ==========
    @GetMapping("/detail/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Warranty warranty = warrantyMapper.selectById(id);
            if (warranty == null || warranty.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "工单不存在");
                return response;
            }
            // 获取操作日志
            QueryWrapper<WarrantyLog> logWrapper = new QueryWrapper<>();
            logWrapper.eq("warranty_id", id);
            logWrapper.orderByAsc("create_time");
            List<WarrantyLog> logs = warrantyLogMapper.selectList(logWrapper);

            // 获取附件列表
            QueryWrapper<WarrantyAttachment> attWrapper = new QueryWrapper<>();
            attWrapper.eq("warranty_id", id);
            attWrapper.eq("deleted", 0);
            attWrapper.orderByAsc("create_time");
            List<WarrantyAttachment> attachments = warrantyAttachmentMapper.selectList(attWrapper);

            Map<String, Object> data = new HashMap<>();
            data.put("warranty", warranty);
            data.put("logs", logs);
            data.put("attachments", attachments);
            response.put("code", 200);
            response.put("data", data);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取详情失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 回单（维修人员完工提交） ==========
    @PostMapping("/return-order")
    public Map<String, Object> returnOrder(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String handleResult = getStr(params, "handleResult");
            String handleContent = getStr(params, "handleContent");
            String operatorName = getStr(params, "operatorName");

            if (handleResult == null || (!"成功".equals(handleResult) && !"失败".equals(handleResult))) {
                response.put("code", 400);
                response.put("message", "回单结果必须选择【成功】或【失败】");
                return response;
            }

            Warranty warranty = warrantyMapper.selectById(id);
            if (warranty == null || warranty.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "工单不存在");
                return response;
            }
            if (!"待安装/维修".equals(warranty.getStatus())) {
                response.put("code", 400);
                response.put("message", "仅【待安装/维修】状态可提交回单");
                return response;
            }

            warranty.setHandleResult(handleResult);
            warranty.setHandleContent(handleContent);
            warranty.setHandleTime(LocalDateTime.now());
            warranty.setStatus("待评价");
            warranty.setUpdateTime(LocalDateTime.now());
            warrantyMapper.updateById(warranty);

            addLog(warranty, "回单", "维修人员[" + operatorName + "]提交回单，结果：" + handleResult + "，处理说明：" + (handleContent != null ? handleContent : ""));

            response.put("code", 200);
            response.put("message", "回单成功，已流转至质检评价");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "回单失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 申请转派 ==========
    @PostMapping("/transfer-apply")
    public Map<String, Object> transferApply(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String transferReason = getStr(params, "transferReason");
            String transferToUserId = getStr(params, "transferToUserId");
            String operatorName = getStr(params, "operatorName");

            if (transferReason == null || transferReason.isEmpty()) {
                response.put("code", 400);
                response.put("message", "转派原因必填");
                return response;
            }

            Warranty warranty = warrantyMapper.selectById(id);
            if (warranty == null || warranty.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "工单不存在");
                return response;
            }
            if (!"待安装/维修".equals(warranty.getStatus())) {
                response.put("code", 400);
                response.put("message", "仅【待安装/维修】状态可申请转派");
                return response;
            }

            // 校验转派次数是否超限
            int currentCount = warranty.getTransferCount() != null ? warranty.getTransferCount() : 0;
            try {
                QueryWrapper<RepairFlowConfig> cfgWrapper = new QueryWrapper<>();
                cfgWrapper.eq("deleted", 0).eq("stage_order", 2);
                RepairFlowConfig stage2Config = repairFlowConfigMapper.selectOne(cfgWrapper);
                if (stage2Config != null && stage2Config.getMaxTransferCount() != null && stage2Config.getMaxTransferCount() > 0) {
                    if (currentCount >= stage2Config.getMaxTransferCount()) {
                        response.put("code", 400);
                        response.put("message", "转派次数已达上限（最多" + stage2Config.getMaxTransferCount() + "次）");
                        return response;
                    }
                }
            } catch (Exception ignored) {
            }

            // 校验目标人员
            User targetUser = userMapper.selectById(Long.valueOf(transferToUserId));
            if (targetUser == null) {
                response.put("code", 400);
                response.put("message", "目标维修人员不存在");
                return response;
            }

            warranty.setTransferReason(transferReason);
            warranty.setTransferToUserId(Long.valueOf(transferToUserId));
            warranty.setTransferToUserName(targetUser.getRealName() != null ? targetUser.getRealName() : targetUser.getUsername());
            warranty.setStatus("转派待审批");
            warranty.setUpdateTime(LocalDateTime.now());
            warrantyMapper.updateById(warranty);

            addLog(warranty, "转派申请", "维修人员[" + operatorName + "]申请转派至[" + warranty.getTransferToUserName() + "]，原因：" + transferReason);

            response.put("code", 200);
            response.put("message", "转派申请已提交，等待管理员审批");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "转派申请失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 转派审批（管理员） ==========
    @PostMapping("/transfer-approve")
    public Map<String, Object> transferApprove(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String approved = getStr(params, "approved"); // "true" / "false"
            String operatorName = getStr(params, "operatorName");

            Warranty warranty = warrantyMapper.selectById(id);
            if (warranty == null || warranty.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "工单不存在");
                return response;
            }
            if (!"转派待审批".equals(warranty.getStatus())) {
                response.put("code", 400);
                response.put("message", "仅【转派待审批】状态可审批");
                return response;
            }

            if ("true".equals(approved)) {
                // 审批通过：分配给新维修人员，递增转派次数
                warranty.setAssignToUserId(warranty.getTransferToUserId());
                warranty.setAssignToUserName(warranty.getTransferToUserName());
                warranty.setAssignTime(LocalDateTime.now());
                warranty.setStatus("待安装/维修");
                warranty.setTransferCount((warranty.getTransferCount() != null ? warranty.getTransferCount() : 0) + 1);
                warranty.setUpdateTime(LocalDateTime.now());
                warrantyMapper.updateById(warranty);
                addLog(warranty, "转派审批通过", "管理员[" + operatorName + "]审批通过，工单已转派至[" + warranty.getAssignToUserName() + "]");
                response.put("message", "转派审批通过，工单已分配至新维修人员");
            } else {
                // 审批驳回：退回原维修人员
                warranty.setStatus("待安装/维修");
                warranty.setUpdateTime(LocalDateTime.now());
                warrantyMapper.updateById(warranty);
                addLog(warranty, "转派审批驳回", "管理员[" + operatorName + "]驳回转派申请，工单退回原维修人员[" + warranty.getAssignToUserName() + "]");
                response.put("message", "转派申请已驳回，工单退回原维修人员");
            }

            response.put("code", 200);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "审批失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 批量转派审批 ==========
    @PostMapping("/transfer-approve-batch")
    public Map<String, Object> transferApproveBatch(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
            String approved = getStr(params, "approved");
            String operatorName = getStr(params, "operatorName");
            int successCount = 0;

            for (Map<String, Object> item : items) {
                Long id = Long.valueOf(item.get("id").toString());
                Warranty warranty = warrantyMapper.selectById(id);
                if (warranty != null && warranty.getDeleted() == 0 && "转派待审批".equals(warranty.getStatus())) {
                    if ("true".equals(approved)) {
                        warranty.setAssignToUserId(warranty.getTransferToUserId());
                        warranty.setAssignToUserName(warranty.getTransferToUserName());
                        warranty.setAssignTime(LocalDateTime.now());
                        warranty.setStatus("待安装/维修");
                        warranty.setTransferCount((warranty.getTransferCount() != null ? warranty.getTransferCount() : 0) + 1);
                        warranty.setUpdateTime(LocalDateTime.now());
                        warrantyMapper.updateById(warranty);
                        addLog(warranty, "转派审批通过", "管理员[" + operatorName + "]批量审批通过，工单转派至[" + warranty.getAssignToUserName() + "]");
                    } else {
                        warranty.setStatus("待安装/维修");
                        warranty.setUpdateTime(LocalDateTime.now());
                        warrantyMapper.updateById(warranty);
                        addLog(warranty, "转派审批驳回", "管理员[" + operatorName + "]批量驳回转派申请");
                    }
                    successCount++;
                }
            }

            response.put("code", 200);
            response.put("message", "批量审批完成，成功处理 " + successCount + " 条");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "批量审批失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 删除工单（管理员） ==========
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Warranty warranty = warrantyMapper.selectById(id);
            if (warranty == null || warranty.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "工单不存在");
                return response;
            }
            warrantyMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Warranty>()
                    .eq(Warranty::getId, id)
                    .set(Warranty::getDeleted, 1)
                    .set(Warranty::getUpdateTime, LocalDateTime.now()));
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 挂单 ==========
    @PostMapping("/hang")
    public Map<String, Object> hang(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String hangReason = getStr(params, "hangReason");
            String hangEstimateTime = getStr(params, "hangEstimateTime");
            String operatorName = getStr(params, "operatorName");

            if (hangReason == null || hangReason.isEmpty()) {
                response.put("code", 400);
                response.put("message", "挂单原因必填");
                return response;
            }

            Warranty warranty = warrantyMapper.selectById(id);
            if (warranty == null || warranty.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "工单不存在");
                return response;
            }
            if (!"待安装/维修".equals(warranty.getStatus())) {
                response.put("code", 400);
                response.put("message", "仅【待安装/维修】状态可发起挂单");
                return response;
            }

            warranty.setHangReason(hangReason);
            warranty.setHangEstimateTime(hangEstimateTime);
            warranty.setHangTime(LocalDateTime.now());
            warranty.setStatus("挂单状态");
            warranty.setUpdateTime(LocalDateTime.now());
            warrantyMapper.updateById(warranty);

            addLog(warranty, "挂单", "维修人员[" + operatorName + "]发起挂单，原因：" + hangReason + "，预计恢复时间：" + (hangEstimateTime != null ? hangEstimateTime : "未设置"));

            response.put("code", 200);
            response.put("message", "挂单成功，工单暂停计时");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "挂单失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 恢复工单（从挂单恢复） ==========
    @PostMapping("/resume")
    public Map<String, Object> resume(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String operatorName = getStr(params, "operatorName");

            Warranty warranty = warrantyMapper.selectById(id);
            if (warranty == null || warranty.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "工单不存在");
                return response;
            }
            if (!"挂单状态".equals(warranty.getStatus())) {
                response.put("code", 400);
                response.put("message", "仅【挂单状态】可恢复工单");
                return response;
            }

            warranty.setStatus("待安装/维修");
            warranty.setReturnTime(LocalDateTime.now());
            warranty.setUpdateTime(LocalDateTime.now());
            warrantyMapper.updateById(warranty);

            addLog(warranty, "恢复工单", "维修人员[" + operatorName + "]手动恢复工单，可继续处理");

            response.put("code", 200);
            response.put("message", "工单已恢复，可继续处理");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "恢复工单失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 质检评价（质检人员） ==========
    @PostMapping("/evaluate")
    public Map<String, Object> evaluate(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(params.get("id").toString());
            Integer rating = params.get("rating") != null ? Integer.valueOf(params.get("rating").toString()) : null;
            String ratingComment = getStr(params, "ratingComment");
            String operatorName = getStr(params, "operatorName");

            if (rating == null || rating < 1 || rating > 5) {
                response.put("code", 400);
                response.put("message", "评分必须在1-5之间");
                return response;
            }

            Warranty warranty = warrantyMapper.selectById(id);
            if (warranty == null || warranty.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "工单不存在");
                return response;
            }
            if (!"待评价".equals(warranty.getStatus())) {
                response.put("code", 400);
                response.put("message", "仅【待评价】状态可进行评价");
                return response;
            }

            warranty.setRating(rating);
            warranty.setRatingComment(ratingComment);
            warranty.setStatus("竣工");
            warranty.setCloseTime(LocalDateTime.now());
            warranty.setUpdateTime(LocalDateTime.now());
            warrantyMapper.updateById(warranty);

            addLog(warranty, "评价", "质检人员[" + operatorName + "]完成评价，评分：" + rating + "星" + (ratingComment != null ? "，评价：" + ratingComment : ""));

            response.put("code", 200);
            response.put("message", "评价完成，工单已竣工归档");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "评价失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 统计数据 ==========
    @GetMapping("/statistics")
    public Map<String, Object> statistics() {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Warranty> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            List<Warranty> all = warrantyMapper.selectList(wrapper);

            LocalDateTime now = LocalDateTime.now();
            long timeoutHours = getRepairTimeoutHours();
            final long timeoutMillis = timeoutHours * 3600_000L;

            // 全部
            Map<String, Object> stats = new HashMap<>();
            stats.put("total", all.size());
            stats.put("installTotal", all.stream().filter(w -> "安装工单".equals(w.getOrderType())).count());
            stats.put("repairTotal", all.size() - all.stream().filter(w -> "安装工单".equals(w.getOrderType())).count());

            // 安装类
            List<Warranty> installList = all.stream().filter(w -> "安装工单".equals(w.getOrderType())).collect(java.util.stream.Collectors.toList());
            Map<String, Object> installStats = new HashMap<>();
            installStats.put("total", installList.size());
            installStats.put("pending", installList.stream().filter(w -> "待安装/维修".equals(w.getStatus())).count());
            installStats.put("transferPending", installList.stream().filter(w -> "转派待审批".equals(w.getStatus())).count());
            installStats.put("hang", installList.stream().filter(w -> "挂单状态".equals(w.getStatus())).count());
            installStats.put("evaluating", installList.stream().filter(w -> "待评价".equals(w.getStatus())).count());
            installStats.put("completed", installList.stream().filter(w -> "竣工".equals(w.getStatus())).count());
            installStats.put("timeout", installList.stream()
                    .filter(w -> "待安装/维修".equals(w.getStatus()) && w.getAssignTime() != null)
                    .filter(w -> java.time.Duration.between(w.getAssignTime(), now).toMillis() > timeoutMillis)
                    .count());

            // 维修类（包含 orderType 为 null 的旧工单）
            List<Warranty> repairList = all.stream().filter(w -> !"安装工单".equals(w.getOrderType())).collect(java.util.stream.Collectors.toList());
            Map<String, Object> repairStats = new HashMap<>();
            repairStats.put("total", repairList.size());
            repairStats.put("pending", repairList.stream().filter(w -> "待安装/维修".equals(w.getStatus())).count());
            repairStats.put("transferPending", repairList.stream().filter(w -> "转派待审批".equals(w.getStatus())).count());
            repairStats.put("hang", repairList.stream().filter(w -> "挂单状态".equals(w.getStatus())).count());
            repairStats.put("evaluating", repairList.stream().filter(w -> "待评价".equals(w.getStatus())).count());
            repairStats.put("completed", repairList.stream().filter(w -> "竣工".equals(w.getStatus())).count());
            repairStats.put("timeout", repairList.stream()
                    .filter(w -> "待安装/维修".equals(w.getStatus()) && w.getAssignTime() != null)
                    .filter(w -> java.time.Duration.between(w.getAssignTime(), now).toMillis() > timeoutMillis)
                    .count());

            stats.put("install", installStats);
            stats.put("repair", repairStats);

            response.put("code", 200);
            response.put("data", stats);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取统计失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 人员业绩统计 ==========
    @GetMapping("/performance")
    public Map<String, Object> performance(@RequestParam(required = false) String month) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Warranty> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            if (month != null && !month.isEmpty()) {
                wrapper.like("create_time", month);
            }
            List<Warranty> all = warrantyMapper.selectList(wrapper);

            // 按维修人员分组统计
            Map<String, Long> countByUser = all.stream()
                    .filter(w -> w.getAssignToUserName() != null)
                    .collect(Collectors.groupingBy(Warranty::getAssignToUserName, Collectors.counting()));

            response.put("code", 200);
            response.put("data", countByUser);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取业绩统计失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 保存附件记录 ==========
    @PostMapping("/save-attachments")
    public Map<String, Object> saveAttachments(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long warrantyId = Long.valueOf(params.get("warrantyId").toString());
            String action = getStr(params, "action");
            List<Map<String, Object>> files = (List<Map<String, Object>>) params.get("files");

            // 查找该工单该 action 最新的日志，将附件关联到该日志，而不是新建日志
            QueryWrapper<WarrantyLog> logWrapper = new QueryWrapper<>();
            logWrapper.eq("warranty_id", warrantyId).eq("action", action).orderByDesc("create_time").last("LIMIT 1");
            WarrantyLog log = warrantyLogMapper.selectOne(logWrapper);
            if (log == null) {
                // 如果没有对应日志则创建
                log = new WarrantyLog();
                log.setWarrantyId(warrantyId);
                Warranty warranty = warrantyMapper.selectById(warrantyId);
                log.setOrderNo(warranty != null ? warranty.getOrderNo() : "");
                log.setAction(action);
                log.setCreateTime(LocalDateTime.now());
                warrantyLogMapper.insert(log);
            }

            if (files != null) {
                for (Map<String, Object> file : files) {
                    WarrantyAttachment att = new WarrantyAttachment();
                    att.setWarrantyId(warrantyId);
                    att.setLogId(log.getId());
                    att.setAction(action);
                    att.setFileName(getStr(file, "name"));
                    att.setFilePath(getStr(file, "path"));
                    att.setFileSize(getLong(file, "size"));
                    att.setFileType(getStr(file, "type"));
                    att.setCreateTime(LocalDateTime.now());
                    att.setDeleted(0);
                    warrantyAttachmentMapper.insert(att);
                }
            }

            response.put("code", 200);
            response.put("message", "附件保存成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "保存附件失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 辅助方法 ==========

    private void addLog(Warranty warranty, String action, String detail) {
        WarrantyLog log = new WarrantyLog();
        log.setWarrantyId(warranty.getId());
        log.setOrderNo(warranty.getOrderNo());
        log.setAction(action);
        log.setActionDetail(detail);
        log.setCreateTime(LocalDateTime.now());
        warrantyLogMapper.insert(log);
    }

    private synchronized String generateOrderNo() {
        String prefix = "WX" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        // 查询今天已有的最大编号
        QueryWrapper<Warranty> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.like("order_no", prefix);
        wrapper.orderByDesc("order_no");
        wrapper.last("LIMIT 1");
        List<Warranty> existing = warrantyMapper.selectList(wrapper);
        int seq = 1;
        if (existing != null && !existing.isEmpty()) {
            String lastNo = existing.get(0).getOrderNo();
            if (lastNo != null && lastNo.length() > prefix.length()) {
                try {
                    seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
                } catch (NumberFormatException e) {
                    seq = 1;
                }
            }
        }
        return prefix + String.format("%04d", seq);
    }

    private long getRepairTimeoutHours() {
        try {
            QueryWrapper<RepairFlowConfig> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            wrapper.eq("stage_order", 2); // 维修环节通常是第二环节
            List<RepairFlowConfig> configs = repairFlowConfigMapper.selectList(wrapper);
            if (configs != null && !configs.isEmpty() && configs.get(0).getTimeLimit() != null && configs.get(0).getTimeLimit() > 0) {
                return configs.get(0).getTimeLimit();
            }
        } catch (Exception e) {
            // ignore
        }
        return 24; // 默认24小时
    }

    private String getStr(Map<String, Object> params, String key) {
        Object val = params.get(key);
        return val != null ? val.toString().trim() : null;
    }

    private Long getLong(Map<String, Object> params, String key) {
        Object val = params.get(key);
        if (val == null) return null;
        try {
            return Long.valueOf(val.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
