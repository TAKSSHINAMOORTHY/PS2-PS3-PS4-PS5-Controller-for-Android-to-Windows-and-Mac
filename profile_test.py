from play_gow import profile,section,keys,values
sample='[UI]\nMode = 1\n[Pad1]\nCross = Keyboard/K\n[Pad2]\nType = None\n'
old=section.search(sample).group()
applied=section.sub(profile,sample)
assert 'Keyboard' not in applied
assert len(set(keys))==len(set(values))==24
assert section.sub(lambda _:old,applied)==sample
print('Temporary PCSX2 profile and restoration passed')
