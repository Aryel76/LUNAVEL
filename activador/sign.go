package main
import("crypto/ecdsa";"crypto/rand";"crypto/x509";"crypto/sha256";"encoding/base64";"encoding/pem";"errors";"os";"regexp";"strings")
func sign(path,request string)(string,error){
 code:=strings.ToUpper(strings.TrimSpace(request))
 if !regexp.MustCompile("^LA1[A-F0-9]{32}$").MatchString(code){return "",errors.New("Copiá el código completo del celular. Empieza por LA1 y tiene 35 caracteres.")}
 raw,e:=os.ReadFile(path);if e!=nil{return "",errors.New("Falta ARIELMOON.pem junto al programa. Extraé el ZIP completo.")}
 block,_:=pem.Decode(raw);if block==nil{return "",errors.New("Archivo de firma ilegible.")}
 key,e:=x509.ParseECPrivateKey(block.Bytes);if e!=nil{return "",e}
 pk,_:=x509.MarshalPKIXPublicKey(&key.PublicKey)
 if base64.StdEncoding.EncodeToString(pk)!="MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAENLDqPYVyzcJdaV/2IWpFjh7vnX+8qNoji7HXajm0R7faPjdzY0LNd+EzVgrSxWP/hMVZuSJUaCs97HLojQQlvA=="{return "",errors.New("Esta clave no corresponde a LUNAVEL AMIGO.")}
 hash:=sha256.Sum256([]byte(code))
 sig,e:=ecdsa.SignASN1(rand.Reader,key,hash[:]);if e!=nil{return "",e}
 return "LV1."+base64.RawURLEncoding.EncodeToString(sig),nil
}
