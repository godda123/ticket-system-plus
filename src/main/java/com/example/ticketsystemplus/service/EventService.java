
package com.example.ticketsystemplus.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.ticketsystemplus.entity.Event;
import com.example.ticketsystemplus.mapper.EventMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventMapper eventMapper;

    public EventService(EventMapper eventMapper) {
        this.eventMapper = eventMapper;
    }

    public List<Event> getEventList() {
        return eventMapper.selectList(new QueryWrapper<>());
    }

    public Event getEventById(Long id) {
        return eventMapper.selectById(id);
    }
}


