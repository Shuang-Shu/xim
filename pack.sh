#!/bin/bash

# 1. 确定目标目录和项目根目录
# 语法解释：${1:-./src} 表示如果第一个参数($1)存在且非空，就用它；否则默认使用 ./src
TARGET_DIR="${1:-./src}"
# 假设项目根目录是执行脚本的当前目录
PROJECT_ROOT=$(pwd)

# 2. 检查目录是否存在
if [ ! -d "$TARGET_DIR" ]; then
    echo "Error: Directory '$TARGET_DIR' not found."
    exit 1
fi

echo "--- Generating file list, excluding files in .gitignore ---"

# 3. 使用 find 查找所有文件，然后使用 git check-ignore 过滤
# 3.1. 查找所有文件
# 3.2. 管道 (|) 传递给 xargs，使用 git check-ignore 检查哪些文件被忽略 (-n)
# 3.3. 管道 (|) 传递给 grep -v，只保留没有被忽略的文件
# 注意：find 默认从当前目录开始，所以路径是相对于 PROJECT_ROOT 的。
find "$TARGET_DIR" -type f | sort | while read -r file; do
    # 检查文件是否被 .gitignore 忽略
    # git check-ignore -q 静默地检查路径。如果文件被忽略，它会返回 0 状态码。
    # 逻辑: 如果 git check-ignore 返回 0，则 'if' 块执行 'continue' 跳过该文件。
    if git check-ignore -q "$file" 2>/dev/null; then
        # echo "Skipping ignored file: $file" # 可以取消注释进行调试
        continue
    fi
    
    # 否则，处理文件
    echo "==== $file ===="
    cat "$file"
    echo "" # 确保文件内容末尾换行
    echo "==================="
    echo "" # 文件块之间增加空行
done

echo "--- Finished listing files. ---"