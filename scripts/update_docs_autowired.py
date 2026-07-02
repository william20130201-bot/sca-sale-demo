#!/usr/bin/env python3
"""
批量更新文档中的实战代码示例：将@Autowired字段注入改为构造器注入
保留教学性质的@Autowired讲解章节（基础知识-02-SpringBoot核心.md中的@Autowired详解章节）
"""

import re
import os

# 需要更新的实战代码示例文件列表
UPDATE_FILES = [
    "docs/basics/基础知识-05-MyBatisPlus持久层.md",
    "docs/basics/基础知识-08-Redis缓存基础.md",
    "docs/basics/基础知识-09-JWT认证安全.md",
    "docs/basics/基础知识-10-RBAC权限模型.md",
    "docs/basics/基础知识-06-Nacos注册配置.md",
    "docs/basics/基础知识-07-SpringCloud Alibaba.md"
]

# 教学性质的@Autowired讲解文件（保留原样）
KEEP_FILES = [
    "docs/basics/基础知识-02-SpringBoot核心.md"  # 专门讲解@Autowired注解原理的章节
]


def update_service_class(content):
    """
    更新Service类中的@Autowired字段注入为构造器注入
    识别模式：
    @Service
    public class XxxServiceImpl {
        @Autowired
        private XxxMapper xxxMapper;
    }

    改为：
    @RequiredArgsConstructor
    @Service
    public class XxxServiceImpl {
        private final XxxMapper xxxMapper;
    }
    """

    # 匹配Service类声明 + @Autowired字段注入
    pattern = r'(@Service\s*(?:←.*?\n)?\s*public class \w+ServiceImpl[^{]*\{\s*\n\s*\n\s*' \
              r'(/\*\*[^*]*\*[^/]*\*/\s*\n\s*)?' \
              r'(@Autowired\s*(?:←.*?\n)?\s*' \
              r'private \w+Mapper \w+Mapper;\s*(?:←.*?\n)?\s*\n\s*)+)'

    # 这个pattern太复杂，改用分步处理
    lines = content.split('\n')
    result_lines = []
    i = 0

    while i < len(lines):
        line = lines[i]

        # 检测Service类声明
        if re.search(r'@Service\s*(?:←.*)?', line) and i + 1 < len(lines):
            # 检查下一行是否是public class XxxServiceImpl
            next_line = lines[i + 1]
            if re.search(r'public class \w+ServiceImpl', next_line):
                # 找到Service类声明，准备添加@RequiredArgsConstructor
                # 先检查是否已有@RequiredArgsConstructor
                if i > 0 and '@RequiredArgsConstructor' in lines[i - 1]:
                    # 已有，跳过
                    result_lines.append(line)
                    i += 1
                    continue

                # 添加@RequiredArgsConstructor注解（在@Service之前）
                result_lines.append('@RequiredArgsConstructor  ← Lombok注解（自动生成构造器）')
                result_lines.append(line)
                i += 1

                # 继续处理类内的字段声明
                # 查找@Autowired字段并改为private final
                while i < len(lines) and not lines[i].strip().startswith('}'):
                    field_line = lines[i]
                    # 匹配 @Autowired private XxxMapper xxxMapper;
                    if re.search(r'@Autowired\s*(?:←.*)?', field_line):
                        # 检查下一行是否是private字段声明
                        if i + 1 < len(lines):
                            next_field_line = lines[i + 1]
                            # 匹配 private XxxMapper xxxMapper;
                            if re.search(r'private \w+Mapper \w+Mapper;', next_field_line):
                                # 删除@Autowired行
                                # 修改private字段为private final
                                i += 1  # 跳过@Autowired行
                                modified_field = re.sub(
                                    r'private (\w+Mapper) (\w+Mapper);',
                                    r'private final \1 \2;',
                                    next_field_line
                                )
                                result_lines.append(modified_field)
                                i += 1
                                continue

                    result_lines.append(field_line)
                    i += 1
                continue

        # 检测@Component类声明（例如JwtAuthFilter）
        if re.search(r'@Component\s*(?:←.*)?', line) and i + 1 < len(lines):
            next_line = lines[i + 1]
            if re.search(r'public class \w+(?:Filter|Service|Controller)', next_line):
                # 找到Component类声明，准备添加@RequiredArgsConstructor
                if i > 0 and '@RequiredArgsConstructor' in lines[i - 1]:
                    result_lines.append(line)
                    i += 1
                    continue

                result_lines.append('@RequiredArgsConstructor  ← Lombok注解（自动生成构造器）')
                result_lines.append(line)
                i += 1

                # 处理@Autowired字段
                while i < len(lines) and not lines[i].strip().startswith('}'):
                    field_line = lines[i]
                    if re.search(r'@Autowired\s*(?:←.*)?', field_line):
                        if i + 1 < len(lines):
                            next_field_line = lines[i + 1]
                            # 匹配 private Xxx xxx;
                            if re.search(r'private \w+ \w+;', next_field_line):
                                i += 1  # 跳过@Autowired行
                                modified_field = re.sub(
                                    r'private (\w+) (\w+);',
                                    r'private final \1 \2;',
                                    next_field_line
                                )
                                result_lines.append(modified_field)
                                i += 1
                                continue

                    result_lines.append(field_line)
                    i += 1
                continue

        result_lines.append(line)
        i += 1

    return '\n'.join(result_lines)


def add_requiredargsconstructor_import(content):
    """添加@RequiredArgsConstructor导入语句（如果不存在）"""

    # 检查是否已有import lombok.RequiredArgsConstructor
    if 'import lombok.RequiredArgsConstructor' in content:
        return content

    # 查找第一个import语句位置
    lines = content.split('\n')
    first_import_idx = -1
    for i, line in enumerate(lines):
        if line.startswith('import '):
            first_import_idx = i
            break

    if first_import_idx == -1:
        return content

    # 在第一个import语句之前插入Lombok导入
    # 查找package语句位置（import应该在package之后）
    package_idx = -1
    for i, line in enumerate(lines):
        if line.startswith('package '):
            package_idx = i
            break

    # 在package语句后插入import lombok.RequiredArgsConstructor
    insert_idx = package_idx + 1 if package_idx != -1 else first_import_idx

    lines.insert(insert_idx, '')
    lines.insert(insert_idx + 1, 'import lombok.RequiredArgsConstructor;  ← Lombok注解（自动生成构造器）')

    return '\n'.join(lines)


def process_file(filepath):
    """处理单个文件"""

    print(f"正在处理文件: {filepath}")

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 添加@RequiredArgsConstructor导入
    content = add_requiredargsconstructor_import(content)

    # 更新Service类中的@Autowired字段注入
    content = update_service_class(content)

    # 写回文件
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)

    print(f"✅ 文件处理完成: {filepath}")


def main():
    """主函数"""

    print("=== 开始批量更新文档中的实战代码示例 ===")
    print(f"待更新文件数量: {len(UPDATE_FILES)}")
    print(f"保留原样文件数量: {len(KEEP_FILES)}")
    print()

    # 处理需要更新的文件
    for filepath in UPDATE_FILES:
        if os.path.exists(filepath):
            process_file(filepath)
        else:
            print(f"⚠️ 文件不存在: {filepath}")

    print("\n保留教学性质的@Autowired讲解文件:")
    for filepath in KEEP_FILES:
        print(f"  - {filepath} (保留原样)")

    print("\n=== 批量更新完成 ===")


if __name__ == "__main__":
    main()