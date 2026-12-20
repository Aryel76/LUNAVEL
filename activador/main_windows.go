package main
import("runtime";"os";"path/filepath";"syscall";"unsafe";"errors";"strings")
var u=syscall.NewLazyDLL("user32.dll")
var k=syscall.NewLazyDLL("kernel32.dll")
func call(n string,a ...uintptr)uintptr{r,_,_:=u.NewProc(n).Call(a...);return r}
func msg(s string,flags uintptr)uintptr{
 t,_:=syscall.UTF16PtrFromString("LUNAVEL AMIGO   •   ARIELMOON")
 m,_:=syscall.UTF16PtrFromString(s)
 r,_,_:=u.NewProc("MessageBoxW").Call(0,uintptr(unsafe.Pointer(m)),uintptr(unsafe.Pointer(t)),flags);return r
}
func run()error{
 owner:=call("CreateWindowExW",0,0x82,0,0,0,0,0,0,0,0,0,0);if owner==0{return errors.New("No se pudo crear la ventana.")};defer call("DestroyWindow",owner)
 if call("OpenClipboard",owner)==0{return errors.New("Portapapeles ocupado. Volvé a intentarlo.")}
 h:=call("GetClipboardData",13)
 if h==0{call("CloseClipboard");return errors.New("Primero copiá el código de tu amigo.")}
 p,_,_:=k.NewProc("GlobalLock").Call(h)
 size,_,_:=k.NewProc("GlobalSize").Call(h)
 var code string
 if p!=0{if size>512{size=512};code=syscall.UTF16ToString(unsafe.Slice((*uint16)(unsafe.Pointer(p)),int(size/2)));k.NewProc("GlobalUnlock").Call(h)}
 call("CloseClipboard")
 exe,_:=os.Executable()
 token,e:=sign(filepath.Join(filepath.Dir(exe),"ARIELMOON.pem"),code);if e!=nil{return e}
 if msg("¿Activar sin vencimiento este celular?\n\n"+strings.TrimSpace(code)+"\n\nSe reemplazará el contenido del portapapeles.",36)!=6{return nil}
 if call("OpenClipboard",owner)==0{return errors.New("Portapapeles ocupado.")}
 b,_:=syscall.UTF16FromString(token)
 mem,_,_:=k.NewProc("GlobalAlloc").Call(0x42,uintptr(len(b)*2))
 addr,_,_:=k.NewProc("GlobalLock").Call(mem)
 ok:=false
 if addr!=0{copy(unsafe.Slice((*uint16)(unsafe.Pointer(addr)),len(b)),b);k.NewProc("GlobalUnlock").Call(mem);ok=call("EmptyClipboard")!=0 && call("SetClipboardData",13,mem)!=0}
 call("CloseClipboard")
 if !ok{msg("Copiá esta respuesta manualmente con Ctrl+C y enviá solo la línea LV1.\n\n"+token,48)}else{msg("Activación copiada. Pegala en el chat de tu amigo con Ctrl+V. Guardá el archivo PEM en privado.",64)}
 return nil
}
func main(){runtime.LockOSThread();if msg("Copiá el código LA1 que te envió tu amigo.\n\nPulsá Aceptar para leerlo del portapapeles y verificarlo.",65)==1{if e:=run();e!=nil{msg(e.Error(),48)}}}
