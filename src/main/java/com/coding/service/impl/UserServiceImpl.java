package com.coding.service.impl;

import com.coding.entity.User;
import com.coding.mapper.UserMapper;
import com.coding.service.IUserService;
import com.coding.mybatis.utils.DomainUtil;
import com.coding.utils.R;
import org.springframework.stereotype.Service;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.coding.utils.RequestPage;
import com.coding.utils.PageResult;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;
import com.coding.utils.PasswordUtil;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-11-02
 */
@Slf4j
@AllArgsConstructor
@Service
public class UserServiceImpl implements IUserService {

    private final UserMapper userMapper;

    @Override
    public PageResult<User> page(Integer role, String roleIn, Integer status, @Validated RequestPage param) {
        PageHelper.startPage(param.getPage(),param.getSize(),DomainUtil.getKeyName(User.class) + " desc");

        List<User> list;
        
        // 如果有roleIn参数，使用自定义查询
        if (roleIn != null && !roleIn.isEmpty()) {
            List<Integer> roles = Arrays.stream(roleIn.split(","))
                    .map(String::trim)
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
            list = userMapper.selectByRoleIn(roles, status);
        } else {
            User query = new User();
            if (role != null) {
                query.setRole(role);
            }
            if (status != null) {
                query.setStatus(status);
            }
            query.setDeleted(0);
            list = userMapper.select(query);
        }
        
        PageInfo<User> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<String> add(User user) {
        if (user == null) {
            return R.createByErrorMessage("添加失败");
        }
        user.setCreateTime(LocalDateTime.now());
        int resultCount = userMapper.insertSelective(user);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> delete(long id) {
        int resultCount = userMapper.deleteByPrimaryKey(id);
        if (resultCount == 0) {
            return R.createByErrorMessage("删除失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> update(User user) {
        if (user.getUserId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        User record = userMapper.selectByPrimaryKey(user.getUserId());
        if (record == null) {
            return R.createByErrorMessage("更新失败，请检查");
        }
        user.setUpdateTime(LocalDateTime.now());
        int resultCount = userMapper.updateByPrimaryKeySelective(user);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<User> findById(long id) {
        User user = userMapper.selectByPrimaryKey(id);
        if (user == null) {
            return R.createByErrorMessage("查找失败");
        }
        return R.createBySuccess(user);
    }

    @Override
    public R<String> updateProfile(User user) {
        if (user.getUserId() == null) {
            return R.createByErrorMessage("用户ID不能为空");
        }
        User record = userMapper.selectByPrimaryKey(user.getUserId());
        if (record == null) {
            return R.createByErrorMessage("用户不存在");
        }

        // 只允许更新部分字段
        User updateUser = new User();
        updateUser.setUserId(user.getUserId());
        updateUser.setUsername(user.getUsername());
        updateUser.setRealName(user.getRealName());
        updateUser.setPhone(user.getPhone());
        updateUser.setEmail(user.getEmail());
        updateUser.setGender(user.getGender());
        updateUser.setUpdateTime(LocalDateTime.now());

        int resultCount = userMapper.updateByPrimaryKeySelective(updateUser);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> changePassword(Long userId, String oldPassword, String newPassword) {
        if (userId == null) {
            return R.createByErrorMessage("用户ID不能为空");
        }
        if (oldPassword == null || oldPassword.isEmpty()) {
            return R.createByErrorMessage("原密码不能为空");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            return R.createByErrorMessage("新密码不能为空");
        }
        if (!PasswordUtil.isValid(newPassword)) {
            return R.createByErrorMessage("新密码长度需为6-32位");
        }

        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null) {
            return R.createByErrorMessage("用户不存在");
        }

        // 验证原密码
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            return R.createByErrorMessage("原密码错误");
        }

        // 更新密码
        User updateUser = new User();
        updateUser.setUserId(userId);
        updateUser.setPassword(PasswordUtil.encode(newPassword));
        updateUser.setUpdateTime(LocalDateTime.now());

        int resultCount = userMapper.updateByPrimaryKeySelective(updateUser);
        if (resultCount == 0) {
            return R.createByErrorMessage("密码修改失败");
        }
        return R.createBySuccess();
    }

}
