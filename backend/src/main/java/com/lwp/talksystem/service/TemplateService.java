package com.lwp.talksystem.service;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.entity.TalkTemplate;
import com.lwp.talksystem.exception.BusinessException;
import com.lwp.talksystem.repository.TalkTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class TemplateService {
    private final TalkTemplateRepository repository;

    public List<TemplateView> list(boolean enabledOnly) {
        List<TalkTemplate> items = enabledOnly ? repository.findByEnabledTrueOrderByName() : repository.findAll();
        return items.stream().map(ViewMapper::template).toList();
    }

    @Transactional
    public TemplateView save(Long id, TemplateRequest request) {
        TalkTemplate item = id == null ? new TalkTemplate() : repository.findById(id)
                .orElseThrow(() -> new BusinessException("模板不存在"));
        if (id == null && repository.existsByName(request.name())) throw new BusinessException("模板名称已存在");
        item.setName(request.name().trim());
        item.setType(request.type().trim());
        item.setOutline(request.outline().trim());
        item.setEnabled(request.enabled() == null || request.enabled());
        return ViewMapper.template(repository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
