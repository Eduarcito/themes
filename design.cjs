const fs=require('fs'), sharp=require('sharp')
const icons='phone message-circle camera globe mail music headphones images video map-pin shopping-bag gamepad-2 clock calendar-days settings calculator folder notebook-pen contacts book-open sun cloud wallet radio compass scan-line send play heart tv mic search'.replace('contacts','contact').split(' ')
const sets=['navidad','cristal','puntos','neon','sakura','orbita']
const svg=(w,h,s)=>Buffer.from('<svg xmlns="http://www.w3.org/2000/svg" width="'+w+'" height="'+h+'" viewBox="0 0 '+w+' '+h+'">'+s+'</svg>')
const seq=(n,f)=>Array.from({length:n},(_,i)=>f(i)).join('')
const grad=(a,b)=>'<linearGradient id="g" x2=".4" y2="1"><stop stop-color="'+a+'"/><stop offset="1" stop-color="'+b+'"/></linearGradient>'
function icon(t,i,frame=false){
 const name=icons[i], path=frame?'':fs.readFileSync('node_modules/lucide-static/icons/'+name+'.svg','utf8').split('>\n').slice(2).join('>\n').split('</svg')[0]
 const badge=[
 '<path d="M51 60 Q61 12 99 22 L125 43 Q94 29 91 62Z" fill="#ff334b"/><path d="M46 61Q70 54 97 63" stroke="white" stroke-width="13" stroke-linecap="round"/><circle cx="124" cy="44" r="9" fill="white"/><path d="M138 136v30m-13-23 26 16m0-16-26 16" stroke="#ffda89" stroke-width="4"/>',
 '<path d="M22 86Q16 12 82 21" stroke="white" fill="none" opacity=".7" stroke-width="4"/><ellipse cx="98" cy="44" rx="63" ry="26" fill="white" opacity=".13"/>',
 '<circle cx="149" cy="44" r="9" fill="#ff352e"/>',
 '<path d="M28 67V40L40 28H93M164 126V151L151 164H105" stroke="#ff35b6" stroke-width="5" fill="none"/>',
 '<g transform="translate(145 48)">'+seq(5,j=>'<ellipse transform="rotate('+72*j+')" cy="-12" rx="7" ry="11" fill="#ffd4de"/>')+'<circle r="5" fill="#f39966"/></g>',
 '<ellipse cx="96" cy="96" rx="92" ry="44" transform="rotate(-40 96 96)" fill="none" stroke="#84efff" stroke-width="3"/><circle cx="155" cy="36" r="9" fill="white"/>'
 ][t]
 const [a,b,c]=[[i%2?'#e44953':'#148474',i%2?'#820d32':'#042c35','#fff4d9'],['#ffffff99','#9fcdff3a','#fff'],['#262627','#101011','#eee'],['#381155','#080822','#48ffff'],['#aa365b','#321634','#fff1ec'],['#166bc8','#091347','#dcfcff']][t]
 const box=t===3?'<path d="M10 40L40 10H182V152L152 182H10Z"': '<rect x="10" y="10" width="172" height="172" rx="'+[49,54,86,0,62,86][t]+'"'
 return svg(192,192,'<defs>'+grad(a,b)+'</defs>'+box+' fill="url(#g)" stroke="'+[ '#ffd68d','#ffffffbb','#333','#23eefe','#ffaaaa','#8cdeff'][t]+'" stroke-width="3"/><g transform="translate(48 '+(t===0?59:48)+') scale(4)" fill="none" stroke="'+c+'" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round">'+path+'</g>'+badge)
}
function wall(t){
 let s='<defs>'+grad(...[[],['#10184c','#427dce'],['#181819','#020204'],['#090724','#511458']][t])+'</defs><rect width="1080" height="2412" fill="url(#g)"/>'
 if(t===1)s+=seq(165,j=>'<ellipse cx="'+(200+4*j)+'" cy="'+(1200+j*4)+'" rx="'+(500+j*2)+'" ry="'+(200+j*1.4)+'" transform="rotate('+(j*.55-64)+' 540 1206)" fill="none" stroke="hsl('+(178+j*.6)+',100%,80%)" stroke-opacity="'+(.1+.8*Math.pow(Math.cos(j*.04),8))+'" stroke-width="4"/>')
 if(t===2)s+=seq(39,i=>seq(64,j=>{let x=i*28,y=j*28+310,d=Math.hypot(x-540,y-1040);return '<circle cx="'+x+'" cy="'+y+'" r="'+(d<500?2+8*Math.pow(Math.cos(d/62),4):1.5)+'" fill="'+(x>650&&y<860?'#ff342b':'#ddd')+'"/>'}))
 if(t===3)s+='<defs><clipPath id="sun"><circle cx="540" cy="850" r="373"/></clipPath></defs><g clip-path="url(#sun)">'+seq(27,i=>'<rect y="'+(470+30*i)+'" width="1080" height="'+(30-i*.8)+'" fill="hsl('+(33-i*3)+',100%,65%)"/>')+'</g>'+seq(42,i=>{let y=1190-((i*291)%444)*Math.abs(i-21)/21;return '<rect x="'+i*26+'" y="'+y+'" width="30" height="700" fill="#09091d" stroke="#30226f"/><rect x="'+(i*26+4)+'" y="'+(y+6)+'" width="4" height="'+(i%5*22)+'" fill="#00faff"/>'})+'<rect y="1300" width="1080" height="1112" fill="#09091d"/><path stroke="#8330cd" stroke-width="3" d="'+seq(21,i=>'M540 1300L'+(i*210-1560)+' 2412M0 '+(1300+i*i*3)+'h1080')+'"/>'
 return svg(1080,2412,s)
}
async function run(){
 const montage=[]
 for(const [t,key] of sets.entries()){
 const dir='packs/'+key+'/'
 fs.mkdirSync(dir,{recursive:true})
 for(let j=0;j<2;j++)await sharp(icon(t,j,true)).png().toFile(dir+'marco'+j+'.png')
 if(t>0&&t<4)await sharp(wall(t)).jpeg({quality:94}).toFile(dir+'fondo.jpg')
 for(const [i,id] of icons.entries())await sharp(icon(t,i)).png().toFile(dir+id+'.png')
 if(!fs.existsSync(dir+'fondo.jpg'))continue
 const tiles=await Promise.all(icons.slice(0,8).map(async(id,i)=>({input:await sharp(dir+id+'.png').resize(77).toBuffer(),left:21+i%4*87,top:580+Math.floor(i/4)*94})))
 const phone=await sharp(dir+'fondo.jpg').resize(380,848).composite([{input:svg(380,848,'<text x="190" y="135" text-anchor="middle" font-family="Arial" font-size="72" font-weight="bold" fill="white">12:24</text>'),left:0,top:0},...tiles]).png().toBuffer()
 montage.push({input:phone,left:20+400*(t%3),top:20+868*Math.floor(t/3)})
 }
 await sharp({create:{width:1220,height:1756,channels:3,background:'#111119'}}).composite(montage).jpeg({quality:92}).toFile('preview.jpg')
}
run().catch(e=>{console.error(e);process.exitCode=1})

