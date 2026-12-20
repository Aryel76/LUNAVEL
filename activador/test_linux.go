package main
import("crypto/sha256";"crypto/ecdsa";"crypto/x509";"encoding/base64";"encoding/pem";"os";"strings")
func main(){
 request:="LA1"+strings.Repeat("A",32)
 token,e:=sign("test.pem",request);if e!=nil{panic(e)}
 sig,_:=base64.RawURLEncoding.DecodeString(token[4:])
 raw,_:=os.ReadFile("test.pem");b,_:=pem.Decode(raw);key,_:=x509.ParseECPrivateKey(b.Bytes)
 for _,s:=range []string{request,request[:34]+"B"}{
 h:=sha256.Sum256([]byte(s))
 if ecdsa.VerifyASN1(&key.PublicKey,h[:],sig)!=(s==request){panic("device validation")}
 }
 if _,err:=sign("test.pem","LA1");err==nil{panic("length")}
}
