package net.risesoft.controller.sync;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.time.FastDateFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import net.risesoft.log.annotation.RiseLog;
import net.risesoft.model.platform.org.Organization;
import net.risesoft.pojo.Y9Result;
import net.risesoft.service.org.Y9OrganizationService;
import net.risesoft.service.permission.cache.IdentityResourceCalculator;
import net.risesoft.util.Y9PlatformUtil;
import net.risesoft.y9.Y9TenantHolder;

/**
 * 同步人员、岗位对应资源
 *
 * @author shidaobang
 * @date 2022/3/30
 */
@RestController
@RequestMapping("/open/sync")
@Slf4j
@RequiredArgsConstructor
public class SyncIdentityResourceController {

    private final FastDateFormat fdf = FastDateFormat.getInstance("yyyy-MM-dd HH:mm:ss");

    private final IdentityResourceCalculator identityResourceCalculator;
    private final Y9OrganizationService y9OrganizationService;

    /**
     * 同步所有租户人员的权限缓存
     *
     * @return {@code Y9Result<Object>}
     */
    @RiseLog()
    @RequestMapping("/identityResources")
    public Y9Result<Object> allTenantIdentityResources() {
        double start = System.currentTimeMillis();
        LOGGER.info("更新人员与（资源、权限）关系表开始时间---->>{}", fdf.format(new Date()));

        List<String> tenantIdList = Y9PlatformUtil.getTenantIds();
        for (String tenantId : tenantIdList) {
            Y9TenantHolder.setCurrentTenantId(tenantId);
            LOGGER.info("更新人员与（资源、权限）关系表租户id---->>{}", tenantId);
            for (Organization organization : y9OrganizationService.list()) {
                this.identityResources(tenantId, organization.getId());
            }
        }

        double end = System.currentTimeMillis();
        double time = end - start;
        LOGGER.info("更新人员与（资源、权限）关系表完成时间--------------->>{}", fdf.format(new Date()));
        LOGGER.info("更新人员与（资源、权限）关系表所用时间--------------->>{}", time);
        return Y9Result.success("同步所有租户人员的权限缓存完成！");
    }

    /**
     * 同步某个租户下人员的权限缓存
     *
     * @param tenantId 租户id
     * @return {@code Y9Result<Object>}
     */
    @RiseLog()
    @RequestMapping("/identityResources/{tenantId}")
    public Y9Result<Object> tenantIdentityResources(@PathVariable String tenantId) {
        double start = System.currentTimeMillis();
        LOGGER.info("更新人员与（资源、权限）关系表开始时间---->>{},租户id---->>{}", fdf.format(new Date()), tenantId);

        Y9TenantHolder.setCurrentTenantId(tenantId);
        for (Organization organization : y9OrganizationService.list()) {
            this.identityResources(tenantId, organization.getId());
        }

        double end = System.currentTimeMillis();
        double time = end - start;
        LOGGER.info("更新人员与（资源、权限）关系表完成时间--------------->>{}", fdf.format(new Date()));
        LOGGER.info("更新人员与（资源、权限）关系表所用时间--------------->>{}", time);
        return Y9Result.success("更新人员与（资源、权限）关系完成！");
    }

    /**
     * 同步某个租户某个组织节点下人员的权限缓存
     *
     * @param tenantId 租户id
     * @param orgUnitId 组织节点id
     * @return {@code Y9Result<Object>}
     */
    @RiseLog()
    @RequestMapping("/identityResources/{tenantId}/{orgUnitId}")
    public Y9Result<Object> identityResources(@PathVariable String tenantId, @PathVariable String orgUnitId) {
        double start = System.currentTimeMillis();
        LOGGER.info("更新人员与（资源、权限）关系表开始时间---->>{},租户id---->>{},组织id---->>>{}", fdf.format(new Date()), tenantId,
            orgUnitId);

        Y9TenantHolder.setCurrentTenantId(tenantId);
        identityResourceCalculator.recalculateByOrgUnitId(orgUnitId);

        double end = System.currentTimeMillis();
        double time = end - start;
        LOGGER.info("更新人员与（资源、权限）关系表完成时间--------------->>{}", fdf.format(new Date()));
        LOGGER.info("更新人员与（资源、权限）关系表所用时间--------------->>{}", time);
        return Y9Result.success("更新人员与（资源、权限）关系完成！");
    }

}
