package com.smarthome.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// право вида ROOM:READ, именно такие строки проверяет @PreAuthorize в контроллерах
@Entity
@Table(name = "permissions", uniqueConstraints = @UniqueConstraint(columnNames = {"permission", "operation"}))
@Getter
@Setter
@NoArgsConstructor
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // к чему доступ: ROOM, DEVICE, MODE, USER, REPORT
    @Column(nullable = false, length = 50)
    private String permission;

    // что можно делать: READ, WRITE, DELETE
    @Column(nullable = false, length = 20)
    private String operation;

    public Permission(String permission, String operation) {
        this.permission = permission;
        this.operation = operation;
    }

    public String getAuthority() {
        return permission + ":" + operation;
    }
}
