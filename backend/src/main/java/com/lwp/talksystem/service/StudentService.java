package com.lwp.talksystem.service;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.entity.StudentProfile;
import com.lwp.talksystem.entity.User;
import com.lwp.talksystem.enums.Role;
import com.lwp.talksystem.exception.BusinessException;
import com.lwp.talksystem.repository.StudentProfileRepository;
import com.lwp.talksystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class StudentService {
    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<StudentView> list(String keyword, String className, String focusLevel) {
        User current = SecurityUtils.currentUser();
        if (current.getRole() == Role.STUDENT) {
            return List.of(ViewMapper.student(byUser(current.getId())));
        }
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        return profileRepository.findAll().stream()
                .filter(p -> key.isBlank() || p.getStudentNo().toLowerCase().contains(key)
                        || p.getUser().getRealName().toLowerCase().contains(key))
                .filter(p -> className == null || className.isBlank() || className.equals(p.getClassName()))
                .filter(p -> focusLevel == null || focusLevel.isBlank() || focusLevel.equals(p.getFocusLevel()))
                .map(ViewMapper::student).toList();
    }

    public StudentView detail(Long userId) {
        User current = SecurityUtils.currentUser();
        if (current.getRole() == Role.STUDENT && !current.getId().equals(userId)) {
            throw new BusinessException("只能查看本人档案");
        }
        return ViewMapper.student(byUser(userId));
    }

    @Transactional
    public StudentView create(StudentRequest request) {
        if (userRepository.existsByUsername(request.username())) throw new BusinessException("用户名已存在");
        if (profileRepository.existsByStudentNo(request.studentNo())) throw new BusinessException("学号已存在");
        User user = new User();
        user.setUsername(request.username().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRealName(request.realName().trim());
        user.setRole(Role.STUDENT);
        user.setPhone(request.phone());
        userRepository.save(user);

        StudentProfile profile = new StudentProfile();
        profile.setUser(user);
        profile.setStudentNo(request.studentNo().trim());
        profile.setCollege(request.college());
        profile.setMajor(request.major());
        profile.setClassName(request.className());
        profile.setDormitory(request.dormitory());
        profile.setFamilyCondition(request.familyCondition());
        profile.setFocusLevel(blankDefault(request.focusLevel(), "NORMAL"));
        profile.setNotes(request.notes());
        return ViewMapper.student(profileRepository.save(profile));
    }

    @Transactional
    public StudentView update(Long userId, StudentUpdateRequest request) {
        StudentProfile profile = byUser(userId);
        User user = profile.getUser();
        if (request.realName() != null && !request.realName().isBlank()) user.setRealName(request.realName());
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.college() != null) profile.setCollege(request.college());
        if (request.major() != null) profile.setMajor(request.major());
        if (request.className() != null) profile.setClassName(request.className());
        if (request.dormitory() != null) profile.setDormitory(request.dormitory());
        if (request.familyCondition() != null) profile.setFamilyCondition(request.familyCondition());
        if (request.focusLevel() != null) profile.setFocusLevel(request.focusLevel());
        if (request.notes() != null) profile.setNotes(request.notes());
        userRepository.save(user);
        return ViewMapper.student(profileRepository.save(profile));
    }

    public byte[] importTemplate() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("学生导入模板");
            String[] headers = {"学号", "姓名", "学院", "专业", "班级", "电话", "宿舍"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
                sheet.setColumnWidth(i, 18 * 256);
            }
            Row example = sheet.createRow(1);
            String[] values = {"20260002", "王同学", "计算机学院", "软件工程", "软件工程 2026-1 班", "13800000000", "1号楼 302"};
            for (int i = 0; i < values.length; i++) example.createCell(i).setCellValue(values[i]);
            workbook.write(output);
            return output.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("模板生成失败：" + e.getMessage());
        }
    }

    @Transactional
    public ImportResult importExcel(MultipartFile file) {
        List<String> errors = new ArrayList<>();
        int success = 0;
        try (InputStream input = file.getInputStream(); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;
                try {
                    String studentNo = formatter.formatCellValue(row.getCell(0)).trim();
                    String realName = formatter.formatCellValue(row.getCell(1)).trim();
                    if (studentNo.isBlank() || realName.isBlank()) continue;
                    if (profileRepository.existsByStudentNo(studentNo) || userRepository.existsByUsername(studentNo)) {
                        throw new BusinessException("学号或账号已存在");
                    }
                    create(new StudentRequest(studentNo, "123456", realName, studentNo,
                            formatter.formatCellValue(row.getCell(2)), formatter.formatCellValue(row.getCell(3)),
                            formatter.formatCellValue(row.getCell(4)), formatter.formatCellValue(row.getCell(5)),
                            formatter.formatCellValue(row.getCell(6)), "", "NORMAL", "Excel 导入"));
                    success++;
                } catch (Exception e) {
                    errors.add("第 " + (rowIndex + 1) + " 行：" + e.getMessage());
                }
            }
        } catch (Exception e) {
            throw new BusinessException("Excel 读取失败：" + e.getMessage());
        }
        return new ImportResult(success, errors.size(), errors);
    }

    public StudentProfile byUser(Long userId) {
        return profileRepository.findByUserId(userId).orElseThrow(() -> new BusinessException("学生档案不存在"));
    }

    private String blankDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
