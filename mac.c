#include <mach/mach_time.h>
#include <IOKit/hidsystem/IOHIDUserDevice.h>
#include <IOKit/hid/IOHIDKeys.h>
static IOHIDUserDeviceRef pad;
int start(const unsigned char *bytes, int size){
    CFMutableDictionaryRef props=CFDictionaryCreateMutable(NULL,0,&kCFTypeDictionaryKeyCallBacks,&kCFTypeDictionaryValueCallBacks);
    CFDataRef data=CFDataCreate(NULL,bytes,size);
    CFDictionarySetValue(props,CFSTR(kIOHIDReportDescriptorKey),data);
    CFDictionarySetValue(props,CFSTR(kIOHIDProductKey),CFSTR("PulsePad"));
    CFDictionarySetValue(props,CFSTR(kIOHIDTransportKey),CFSTR("Virtual"));
    pad=IOHIDUserDeviceCreateWithProperties(NULL,props,0); if(pad){ IOHIDUserDeviceSetDispatchQueue(pad,dispatch_queue_create("pulse", NULL)); IOHIDUserDeviceActivate(pad); }
    CFRelease(data);
    CFRelease(props);
    return pad!=NULL;
}
int report(unsigned char *bytes){
    return IOHIDUserDeviceHandleReportWithTimeStamp(pad,mach_absolute_time(),bytes,10);
}
