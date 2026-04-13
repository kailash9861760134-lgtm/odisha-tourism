import os, re, urllib.request

java_path = 'src/main/java/com/example/odishatourism/DataLoader.java'
with open(java_path, 'r', encoding='utf-8') as f:
    content = f.read()

urls = list(set(re.findall(r'"(https://upload[^"]+)"', content)))
os.makedirs('src/main/resources/static/images', exist_ok=True)

for url in urls:
    # Extract just the filename without % encodings
    filename = url.split('/')[-1]
    
    local_path = '/images/' + filename
    out_file = 'src/main/resources/static/images/' + filename
    
    print('Downloading', filename)
    try:
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
        data = urllib.request.urlopen(req).read()
        with open(out_file, 'wb') as f_out:
            f_out.write(data)
        
        # Globally replace in file
        content = content.replace(url, local_path)
    except Exception as e:
        print('Error:', url, e)

with open(java_path, 'w', encoding='utf-8') as f:
    f.write(content)
