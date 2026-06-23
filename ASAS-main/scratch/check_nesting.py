import re
from bs4 import BeautifulSoup

with open("scratch/rendered_jsp.txt", "r", encoding="utf8") as f:
    html = f.read()

soup = BeautifulSoup(html, "html.parser")
for i in range(1, 4):
    sg = soup.find(id=f"stepGroup-{i}")
    if sg:
        parent = sg.parent
        print(f"stepGroup-{i} is inside: {parent.name} id={parent.get('id')} class={parent.get('class')}")
