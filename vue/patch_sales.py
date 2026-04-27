import re

file_path = 'd:/mall/shop/vue/src/views/front/Home.vue'
with open(file_path, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('{{item.sales}}', '{{item.sales || 0}}')

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(content)
print("done")
