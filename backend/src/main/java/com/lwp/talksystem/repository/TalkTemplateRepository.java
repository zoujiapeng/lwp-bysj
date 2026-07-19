package com.lwp.talksystem.repository;

import com.lwp.talksystem.entity.TalkTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TalkTemplateRepository extends JpaRepository<TalkTemplate, Long> {
    List<TalkTemplate> findByEnabledTrueOrderByName();
    boolean existsByName(String name);
}
