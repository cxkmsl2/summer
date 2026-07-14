package com.factory.config;

import com.factory.entity.*;
import com.factory.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final MaterialMapper materialMapper;
    private final BomMapper bomMapper;
    private final BomDetailMapper bomDetailMapper;
    private final RoutingMapper routingMapper;
    private final RoutingStepMapper routingStepMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            log.info("Demo data already exists, skipping initialization");
            return;
        }

        log.info("=== Initializing demo data ===");

        // Create demo users for each role
        createUser("admin", "管理员", 1L);
        createUser("planner", "张计划", 2L);
        createUser("warehouse", "李仓管", 3L);
        createUser("operator", "王操作", 4L);
        createUser("qa", "赵质检", 5L);
        createUser("manager", "陈主管", 6L);
        createUser("maintenance", "刘维护", 7L);
        log.info("Created 7 demo users");

        // Create materials
        Material abs = createMaterial("RAW-001", "ABS塑料颗粒", 3, "KG", "通用级");
        Material motor = createMaterial("RAW-002", "微型马达", 3, "PCS", "3V直流");
        Material tire = createMaterial("RAW-003", "橡胶轮胎", 3, "PCS", "直径30mm");
        Material circuitBoard = createMaterial("RAW-004", "遥控电路板", 3, "PCS", "2.4G");
        Material carShell = createMaterial("SEMI-001", "注塑车壳", 2, "PCS", "ABS材质");
        Material carChassis = createMaterial("SEMI-002", "组装底盘", 2, "PCS", "含马达轮胎");
        Material remoteCar = createMaterial("FIN-001", "遥控赛车", 1, "PCS", "1:24比例", 1);
        Material pullbackCar = createMaterial("FIN-002", "回力小车", 1, "PCS", "标准款", 1);
        log.info("Created 9 materials");

        // Create BOM for remote car
        Bom bom = new Bom();
        bom.setParentMaterialId(remoteCar.getId());
        bom.setVersion("V1.0");
        bom.setStatus(1);
        bom.setCreateTime(LocalDateTime.now());
        bomMapper.insert(bom);

        createBomDetail(bom.getId(), carChassis.getId(), new BigDecimal("1"), "底座");
        createBomDetail(bom.getId(), carShell.getId(), new BigDecimal("1"), "外壳");
        createBomDetail(bom.getId(), circuitBoard.getId(), new BigDecimal("1"), "电路");
        log.info("Created BOM for remote car");

        // BOM for semi-finished chassis
        Bom bom2 = new Bom();
        bom2.setParentMaterialId(carChassis.getId());
        bom2.setVersion("V1.0");
        bom2.setStatus(1);
        bom2.setCreateTime(LocalDateTime.now());
        bomMapper.insert(bom2);

        createBomDetail(bom2.getId(), motor.getId(), new BigDecimal("1"), "马达");
        createBomDetail(bom2.getId(), tire.getId(), new BigDecimal("4"), "轮胎");
        log.info("Created BOM for chassis");

        // Create routing for remote car
        Routing routing = new Routing();
        routing.setMaterialId(remoteCar.getId());
        routing.setName("遥控车标准工艺");
        routingMapper.insert(routing);

        createRoutingStep(routing.getId(), 1, "注塑成型", "WC-01", new BigDecimal("30"));
        createRoutingStep(routing.getId(), 2, "半成品组装", "WC-02", new BigDecimal("45"));
        createRoutingStep(routing.getId(), 3, "电路板焊接", "WC-03", new BigDecimal("20"));
        createRoutingStep(routing.getId(), 4, "总装装配", "WC-04", new BigDecimal("40"));
        createRoutingStep(routing.getId(), 5, "功能测试", "WC-05", new BigDecimal("15"));
        createRoutingStep(routing.getId(), 6, "包装入库", "WC-06", new BigDecimal("10"));
        log.info("Created routing for remote car");

        // Create sample sales order
        SalesOrder so = new SalesOrder();
        so.setOrderNo("SO20240701001");
        so.setCustomerName("玩具城批发商");
        so.setOrderDate(LocalDateTime.now());
        so.setDeliveryDate(LocalDate.now().plusDays(14));
        so.setStatus(1);
        so.setCreateTime(LocalDateTime.now());
        salesOrderMapper.insert(so);

        SalesOrderItem soi = new SalesOrderItem();
        soi.setOrderId(so.getId());
        soi.setMaterialId(remoteCar.getId());
        soi.setQuantity(500);
        soi.setPrice(new BigDecimal("35.00"));
        salesOrderItemMapper.insert(soi);
        log.info("Created sample sales order");
    }

    private void createUser(String username, String realName, Long roleId) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRealName(realName);
        user.setRoleId(roleId);
        user.setStatus(1);
        userMapper.insert(user);
    }

    private Material createMaterial(String code, String name, int category, String unit, String spec) {
        return createMaterial(code, name, category, unit, spec, 0);
    }

    private Material createMaterial(String code, String name, int category, String unit, String spec, int enableSerial) {
        Material m = new Material();
        m.setMaterialCode(code);
        m.setName(name);
        m.setCategory(category);
        m.setUnit(unit);
        m.setSpec(spec);
        m.setEnableSerial(enableSerial);
        materialMapper.insert(m);
        return m;
    }

    private void createBomDetail(Long bomId, Long childMaterialId, BigDecimal qty, String position) {
        BomDetail bd = new BomDetail();
        bd.setBomId(bomId);
        bd.setChildMaterialId(childMaterialId);
        bd.setQuantity(qty);
        bd.setPosition(position);
        bomDetailMapper.insert(bd);
    }

    private void createRoutingStep(Long routingId, int seq, String name, String wc, BigDecimal hours) {
        RoutingStep rs = new RoutingStep();
        rs.setRoutingId(routingId);
        rs.setStepSeq(seq);
        rs.setStepName(name);
        rs.setWorkCenter(wc);
        rs.setDefaultManHours(hours);
        routingStepMapper.insert(rs);
    }
}
