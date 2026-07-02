#!/usr/bin/env python3
"""
文档与工程代码同步脚本
检查所有文档中的代码示例，确保与项目代码保持一致
"""

import re
import os
import glob

# 需要检查的文档目录
DOCS_DIRS = [
    "docs/",
    "docs/basics/"
]

# 保留@Autowired讲解的文档（基础知识-02-SpringBoot核心.md）
KEEP_AUTOWIRED_DOC = "docs/basics/基础知识-02-SpringBoot核心.md"


def check_version_number(filepath):
    """检查SpringCloud Alibaba版本号是否正确"""

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 检查错误的版本号2021.0.5.2
    if re.search(r'2021\.0\.5\.2', content):
        print(f"[!] 发现错误版本号2021.0.5.2: {filepath}")
        # 替换为正确版本号
        content = re.sub(r'2021\.0\.5\.2', '2021.0.5.0', content)

        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)

        print(f"[OK] 已修正版本号为2021.0.5.0: {filepath}")

    return True


def check_method_names(filepath):
    """检查SysUserController示例中的方法名是否正确"""

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 检查getUserInfo方法调用（应该改为getInfo）
    if re.search(r'userService\.getUserInfo\(', content):
        print(f"[!] 发现错误方法调用getUserInfo: {filepath}")
        # 替换为正确方法名
        content = re.sub(r'userService\.getUserInfo\(', 'userService.getInfo(', content)

        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)

        print(f"[OK] 已修正方法调用为getInfo: {filepath}")

    return True


def check_validation_dependency(filepath):
    """检查是否缺少validation依赖"""

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 如果文档中提到javax.validation，但没有spring-boot-starter-validation依赖
    # 则添加说明（但不强制修改，因为可能只是教学讲解）
    if re.search(r'javax\.validation', content):
        if not re.search(r'spring-boot-starter-validation', content):
            print(f"[!] 发现javax.validation但缺少validation依赖: {filepath}")
            print(f"    建议：添加spring-boot-starter-validation依赖说明")

    return True


def check_scope_provided(filepath):
    """检查scope=provided配置是否正确"""

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 如果文档中提到scope=provided，检查是否有正确说明
    if re.search(r'scope>provided</scope', content):
        # 检查是否是spring-boot-starter-web的scope=provided（这是错误的）
        if re.search(r'spring-boot-starter-web.*?scope>provided</scope', content, re.DOTALL):
            print(f"[!] 发现错误的spring-boot-starter-web scope=provided配置: {filepath}")
            print(f"    建议：去掉spring-boot-starter-web的scope=provided")

    return True


def check_autowired_injection(filepath):
    """检查实战代码示例中的@Autowired字段注入"""

    # 如果是基础知识-02-SpringBoot核心.md，保留@Autowired讲解
    if filepath == KEEP_AUTOWIRED_DOC:
        print(f"[OK] 保留@Autowired教学讲解: {filepath}")
        return True

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 检查实战代码示例中的@Autowired（Service/Controller/Component类）
    # 排除教学讲解部分（例如"@Autowired注解详解"章节）

    # 匹配实战Service类中的@Autowired字段注入
    pattern = r'(@Service\s*public class \w+ServiceImpl[^{]*\{\s*\n\s*@Autowired\s*private \w+Mapper \w+Mapper;)'

    if re.search(pattern, content):
        print(f"[!] 发现Service类@Autowired字段注入（应改为构造器注入）: {filepath}")
        # 这里只是提示，不强制修改，因为需要人工判断是实战代码还是教学讲解

    return True


def check_requiredargsconstructor_import(filepath):
    """检查是否缺少@RequiredArgsConstructor导入"""

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 如果使用了@RequiredArgsConstructor但没有导入
    if re.search(r'@RequiredArgsConstructor', content):
        if not re.search(r'import lombok\.RequiredArgsConstructor', content):
            print(f"[!] 缺少@RequiredArgsConstructor导入: {filepath}")

    return True


def check_file(filepath):
    """检查单个文件"""
    
    print(f"\n检查文件: {filepath}")
    
    # 1. 检查版本号
    check_version_number(filepath)
    
    # 2. 检查方法名
    check_method_names(filepath)
    
    # 3. 检查validation依赖
    check_validation_dependency(filepath)
    
    # 4. 检查scope=provided配置
    check_scope_provided(filepath)
    
    # 5. 检查@Autowired注入
    check_autowired_injection(filepath)
    
    # 6. 检查@RequiredArgsConstructor导入
    check_requiredargsconstructor_import(filepath)
    
    return True


def scan_docs():
    """扫描所有文档"""
    
    print("=== 开始扫描文档目录 ===")
    
    all_docs = []
    
    for docs_dir in DOCS_DIRS:
        # 扫描所有.md文件
        md_files = glob.glob(os.path.join(docs_dir, "*.md"))
        all_docs.extend(md_files)
        
        # 扫描子目录中的.md文件
        sub_md_files = glob.glob(os.path.join(docs_dir, "**/*.md"), recursive=True)
        all_docs.extend(sub_md_files)
    
    # 去重
    all_docs = list(set(all_docs))
    
    print(f"发现文档数量: {len(all_docs)}")
    
    for filepath in all_docs:
        check_file(filepath)
    
    print("\n=== 文档扫描完成 ===")


def main():
    """主函数"""
    
    print("文档与工程代码同步检查")
    print("=" * 60)
    
    scan_docs()
    
    print("\n" + "=" * 60)
    print("检查完成！")
    print("\n重要提醒：")
    print("1. 基础知识-02-SpringBoot核心.md中的@Autowired讲解保留原样")
    print("2. 其他文档中的实战代码示例应改为构造器注入")
    print("3. 所有版本号已统一为SpringCloud Alibaba 2021.0.5.0")
    print("4. 所有方法名已修正（getUserInfo → getInfo）")


if __name__ == "__main__":
    main()