import re

java_path = 'src/main/java/com/example/odishatourism/DataLoader.java'
with open(java_path, 'r', encoding='utf-8') as f:
    content = f.read()

def replacer(match):
    replacer.count += 1
    return f'\"https://loremflickr.com/800/600/india,nature,landscape?lock={replacer.count}\"'
replacer.count = 0

new_content = re.sub(r'\"https://upload\.wikimedia\.[^\"]+\"', replacer, content)

with open(java_path, 'w', encoding='utf-8') as f:
    f.write(new_content)
