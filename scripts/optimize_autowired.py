#!/usr/bin/env python3
"""
批量优化@Autowired字段注入为构造器注入
用法：python optimize_autowired.py
"""
import re
import os

# 需要优化的文件列表
FILES_TO_OPTIMIZE = [
    "sca-auth/src/main/java/com/sca/auth/service/impl/AuthServiceImpl.java",
    "sca-inventory/src/main/java/com/sca/inventory/controller/ScaInventoryController.java",
    "sca-inventory/src/main/java/com/sca/inventory/service/impl/ScaInventoryServiceImpl.java",
    "sca-system/src/main/java/com/sca/system/controller/SysUserController.java",
    "sca-system/src/main/java/com/sca/system/controller/SysDeptController.java",
    "sca-system/src/main/java/com/sca/system/controller/SysMenuController.java",
    "sca-system/src/main/java/com/sca/system/controller/SysRoleController.java",
    "sca-system/src/main/java/com/sca/system/service/impl/SysUserServiceImpl.java",
    "sca-system/src/main/java/com/sca/system/service/impl/SysRoleServiceImpl.java",
    "sca-gateway/src/main/java/com/sca/gateway/filter/JwtAuthFilter.java",
    "sca-product/src/main/java/com/sca/product/controller/ScaCategoryController.java",
    "sca-product/src/main/java/com/sca/product/controller/ScaProductController.java",
    "sca-product/src/main/java/com/sca/product/service/impl/ScaProductServiceImpl.java",
    "sca-common/sca-common-redis/src/main/java/com/sca/common/redis/RedisService.java",
]

def optimize_file(file_path):
    """优化单个文件"""
    print(f"正在优化: {file_path}")
    
    if not os.path.exists(file_path):
        print(f"  [SKIP] 文件不存在，跳过")
        return
    
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 检查是否需要优化
    if '@Autowired' not in content:
        print(f"  [OK] 无需优化（没有@Autowired）")
        return
    
    # 优化步骤1：添加@RequiredArgsConstructor注解
    # 查找类注解位置（@RestController/@Service/@Component等）
    class_annotation_pattern = r'(@RestController|@Service|@Component|@Controller|@Filter)\s*\n'
    if '@RequiredArgsConstructor' not in content:
        # 查找import lombok位置，如果没有则添加
        if 'import lombok' not in content:
            # 在package后面添加import lombok.RequiredArgsConstructor;
            import_pattern = r'(package\s+[\w\.]+;\s*\n)'
            content = re.sub(import_pattern, r'\1import lombok.RequiredArgsConstructor;\n', content)
        else:
            # 查找现有lombok import，添加RequiredArgsConstructor
            lombok_import_pattern = r'import lombok\.(\w+);\s*\n'
            content = re.sub(lombok_import_pattern, r'import lombok.\1;\nimport lombok.RequiredArgsConstructor;\n', content)
        
        # 在类注解前添加@RequiredArgsConstructor
        content = re.sub(class_annotation_pattern, r'@RequiredArgsConstructor\n\1', content)
    
    # 优化步骤2：删除@Autowired注解，将private改为private final
    autowired_pattern = r'@Autowired\s*\n\s*private\s+(\w+)\s+(\w+);'
    matches = re.findall(autowired_pattern, content)
    
    if matches:
        # 替换@Autowired字段为final字段
        content = re.sub(autowired_pattern, r'private final \1 \2;', content)
        print(f"  [DONE] 优化完成（替换了{len(matches)}个@Autowired）")
    else:
        print(f"  [OK] 无需优化@Autowired")
    
    # 写回文件
    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)

def main():
    """主函数"""
    print("=== Batch Optimize @Autowired Field Injection to Constructor Injection ===")
    print(f"准备优化{len(FILES_TO_OPTIMIZE)}个文件...\n")
    
    success_count = 0
    for file_path in FILES_TO_OPTIMIZE:
        try:
            optimize_file(file_path)
            success_count += 1
        except Exception as e:
            print(f"  [ERROR] 优化失败: {e}")
    
    print(f"\n=== 优化完成 ===")
    print(f"成功优化: {success_count}/{len(FILES_TO_OPTIMIZE)}个文件")
    print("\n下一步操作:")
    print("1. VSCode刷新项目（Ctrl+Shift+P → Java: Clean Java Language Server Workspace）")
    print("2. 检查编译错误是否消失")
    print("3. 重新启动项目验证")

if __name__ == "__main__":
    main()