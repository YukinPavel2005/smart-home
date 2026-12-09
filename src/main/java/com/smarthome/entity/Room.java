package com.smarthome.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

// комната: где находится, кто за неё отвечает, какие в ней устройства и какой режим включён
@Entity
@Table(name = "rooms")
@Getter
@Setter
@NoArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // менеджер комнаты: у одного пользователя может быть много комнат (ManyToOne)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private User manager;

    // mappedBy: связь хранится на стороне Device, в колонке room_id
    @OneToMany(mappedBy = "room")
    @OrderBy("id")
    private List<Device> devices = new ArrayList<>();

    @Column(nullable = false)
    private String location;

    // режим, который сейчас включён в комнате, может быть пустым
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mode_id")
    private Mode mode;
}
