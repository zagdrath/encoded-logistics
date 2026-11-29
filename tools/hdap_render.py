import sys,os,numpy as np
sys.path.insert(0,'/home/claude/hdap/tools'); sys.path.insert(1,'/home/claude/elrepo/tools'); os.chdir('/home/claude/hdap/root')
from mcrender import block_quads, model_quads, render, load_tex
def cube(x,y,z,tex,faces):
    t=load_tex('encodedlogistics:block/'+tex); Q=[]
    V={'up':[(x,y+1,z),(x+1,y+1,z),(x+1,y+1,z+1),(x,y+1,z+1)],'north':[(x+1,y+1,z),(x,y+1,z),(x,y,z),(x+1,y,z)],'down':[(x,y,z+1),(x+1,y,z+1),(x+1,y,z),(x,y,z)]}
    SHd={'up':1.0,'north':0.8,'down':0.5}
    for f in faces: Q.append((np.array(V[f],float),np.array([(0,0),(16,0),(16,16),(0,16)],float),t,SHd[f],False))
    return Q
OUT='/home/claude/hdap/previews/'; os.makedirs(OUT,exist_ok=True)
def room():
    Q=[]
    for X in range(-3,10):
        for Z in range(-4,2): Q+=cube(X,-1,Z,'_floor',('up',))
        for Y in range(0,3): Q+=cube(X,Y,1,'_wall',('north',))
    return Q
Q=room()
Q+=block_quads('access_point',{'facing':'north','state':'online'},(0,1,0),0)                 # the current AP, for size
for i,st in enumerate(('active','idle','linking','full')):
    Q+=block_quads('hd_access_point',{'facing':'north','state':st},(2+i*1.6,1,0),0)
render(Q,(4.0,1.75,-4.0),(4.0,1.4,0.6),W=1500,Hh=700,fov=50,ss=2).save(OUT+'hd_ap_states.png')
C=room()+block_quads('access_point',{'facing':'north','state':'online'},(0,1,0),0)+block_quads('hd_access_point',{'facing':'north','state':'active'},(1.6,1,0),0)
render(C,(1.6,1.95,-1.6),(1.3,1.45,0.6),W=1100,Hh=700,fov=50,ss=2).save(OUT+'hd_ap_vs_ap.png')
F=room()+block_quads('hd_access_point',{'facing':'up','state':'active'},(0,0,-2),0)
render(F,(1.4,1.3,-3.6),(0.5,0.1,-1.5),W=900,Hh=650,fov=45,ss=2).save(OUT+'hd_ap_floor.png')
I=model_quads('encodedlogistics:item/hd_access_point',0,0,(0,0,0))+model_quads('encodedlogistics:block/wireless/hd_access_point_active',0,0,(0,0,0),0)
render(I,(1.6,1.6,-1.0),(0.5,0.1,0.5),W=600,Hh=600,fov=45,ss=2).save(OUT+'hd_ap_item.png')
print('rendered')
