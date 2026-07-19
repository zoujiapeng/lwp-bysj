package com.lwp.talksystem.config;

import com.lwp.talksystem.entity.*;
import com.lwp.talksystem.enums.*;
import com.lwp.talksystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final TalkTemplateRepository templateRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User admin = user("admin", "admin123", "系统管理员", Role.ADMIN, "学生工作处");
            User teacher = user("teacher", "teacher123", "张老师", Role.TEACHER, "计算机学院");
            User student = user("student", "student123", "李同学", Role.STUDENT, "计算机学院");
            userRepository.save(admin);
            userRepository.save(teacher);
            userRepository.save(student);

            StudentProfile profile = new StudentProfile();
            profile.setUser(student);
            profile.setStudentNo("20260001");
            profile.setCollege("计算机学院");
            profile.setMajor("软件工程");
            profile.setClassName("软件工程 2026-1 班");
            profile.setDormitory("1号楼 301");
            profile.setFocusLevel("NORMAL");
            profile.setNotes("系统初始化示例学生，可直接修改");
            profileRepository.save(profile);
        }

        if (templateRepository.count() == 0) {
            template("学业困难谈话", "学习", "了解课程完成情况；定位主要困难；核实现有学习安排；确定一项可执行改进；约定回访时间");
            template("就业规划谈话", "就业", "了解就业意向；梳理能力与岗位差距；确认近期投递或学习任务；提供学校就业资源；约定反馈节点");
            template("日常关怀谈话", "生活", "了解近期生活状态；询问实际困难；确认可用支持资源；明确学生和教师下一步行动；必要时安排回访");
        }
    }

    private User user(String username, String password, String realName, Role role, String department) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setRole(role);
        user.setDepartment(department);
        return user;
    }

    private void template(String name, String type, String outline) {
        TalkTemplate template = new TalkTemplate();
        template.setName(name);
        template.setType(type);
        template.setOutline(outline);
        templateRepository.save(template);
    }
}
