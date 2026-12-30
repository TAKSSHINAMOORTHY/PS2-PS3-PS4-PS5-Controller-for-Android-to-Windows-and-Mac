"""One PulsePad per receiver. Use only on a private network."""
import ctypes
import pathlib
import secrets
import socket
import struct
import sys
import time

NEUTRAL = bytes([0,0,8,128,128,128,128,0,0])
ROOT = pathlib.Path(__file__).resolve().parent

def backend():
    if sys.platform == "darwin":
        lib = ctypes.CDLL(str(ROOT / "pad.dylib"))
        raw = (ROOT / "Report.java").read_text().split('HID="')[1].split('"')[0]
        desc = bytes.fromhex(raw)
        if not lib.start(desc,len(desc)):
            sys.exit("macOS refused virtual HID creation. Try direct Bluetooth.")
        def emit(data):
            if lib.report(b'\x01'+data):
                sys.exit("macOS rejected the input report")
        return emit
    import vgamepad as vg
    pad = vg.VX360Gamepad()
    masks = (4096,8192,16384,32768,256,512,32,16,64,128,1024)
    hats = (1,9,8,10,2,6,4,5,0)
    def emit(data):
        keys,hat,x,y,u,v,l,r = struct.unpack('<H7B',data)
        pad.reset()
        for i,mask in enumerate(masks):
            if keys & (1<<i):
                pad.press_button(button=vg.XUSB_BUTTON(mask))
        for mask in (1,2,4,8):
            if hats[hat]&mask:
                pad.press_button(button=vg.XUSB_BUTTON(mask))
        pad.left_joystick((x-128)*258,(128-y)*258)
        pad.right_joystick((u-128)*258,(128-v)*258)
        pad.left_trigger(l)
        pad.right_trigger(r)
        pad.update()
    return emit

import zlib
import ipaddress

def subscribe():
    b = bytearray(struct.pack('<4sHHIII8x',b'DSUC',1001,12,0,secrets.randbits(32),0x100002))
    struct.pack_into('<I',b,8,zlib.crc32(b))
    return b

def decode(b):
    if len(b)!=100 or b[:8]!=b'DSUS\xe9\x03T\0':
        return None
    if struct.unpack_from('<I',b,8)[0]!=zlib.crc32(b[:8]+bytes(4)+b[12:]):
        return None
    if b[16:22]!=bytes([2,0,16,0,0,2]) or b[31]!=1:
        return None
    a,f,home,_,x,y,u,v=b[36:44]
    buttons=(f&32,f&64,f&16,f&128,f&4,f&8,a&1,a&8,a&2,a&4,home)
    keys=sum(1<<i for i,k in enumerate(buttons) if k)
    hat={16:0,48:1,32:2,96:3,64:4,192:5,128:6,144:7}.get(a&240,8)
    return struct.pack('<H7B',keys,hat,x or 1,(-y)%256 or 1,u or 1,(-v)%256 or 1,b[55],b[54])

def main():
    if len(sys.argv)!=2:
        sys.exit('Usage: python3 receiver.py PHONE_IPV4')
    ip=ipaddress.IPv4Address(sys.argv[1])
    if not any(ip in ipaddress.ip_network(n) for n in ('10.0.0.0/8','172.16.0.0/12','192.168.0.0/16')):
        sys.exit('Select a private Wi-Fi or USB tether address')
    emit=backend()
    emit(NEUTRAL)
    request=subscribe()
    with socket.socket(socket.AF_INET,socket.SOCK_DGRAM) as sock:
        sock.connect((str(ip),26760))
        sock.settimeout(.025)
        last=renew=0
        counter=None
        print('Waiting for PulsePad at',ip)
        try:
            while True:
                now=time.monotonic()
                if now>=renew:
                    sock.send(request)
                    renew=now+1
                if counter is not None and now-last>.25:
                    emit(NEUTRAL)
                    counter=None
                    print('Input paused')
                try:
                    b=sock.recv(128)
                except (socket.timeout,ConnectionResetError,ConnectionRefusedError):
                    continue
                state=decode(b)
                if state is None:
                    continue
                seq=struct.unpack_from('<I',b,32)[0]
                if counter is not None and not 0<((seq-counter)&0xffffffff)<0x80000000:
                    continue
                if counter is None:
                    print('Receiving gamepad input')
                last,counter=now,seq
                emit(state)
        except KeyboardInterrupt:
            pass
        finally:
            emit(NEUTRAL)

if __name__=='__main__':
    main()
