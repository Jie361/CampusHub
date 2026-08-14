package org.example.backend.entity;

import lombok.Data;

@Data
public class Admin extends User {
    // 管理员继承用户所有属性，新增专属方法（此处仅定义属性，方法可在Service层实现）

    // 无参构造
    public Admin() {
        super();
        this.setRole(UserRole.ADMIN); // 强制设置为管理员角色
    }
}