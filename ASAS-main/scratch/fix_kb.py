import sys

file_path = "c:/Users/Manuel_Dongo/Music/Importease_Aduanero_Final/src/main/webapp/js/knowledge-base.js"
with open(file_path, "r", encoding="utf-8") as f:
    lines = f.readlines()

# find the last 'const IMPORTEASE_KNOWLEDGE = {'
start_idx = -1
for i, line in enumerate(lines):
    if line.startswith('const IMPORTEASE_KNOWLEDGE = {'):
        start_idx = i

if start_idx > 0:
    new_lines = lines[start_idx:]
    with open(file_path, "w", encoding="utf-8") as f:
        f.writelines(new_lines)
    print(f"Removed first {start_idx} lines.")
else:
    print("Not found or already at 0.")
