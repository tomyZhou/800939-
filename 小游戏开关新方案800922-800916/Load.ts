import { sys, _decorator, Component, Node,UITransform,view,tween,Vec3,native } from 'cc';
const { ccclass, property } = _decorator;

@ccclass('load')
export class load extends Component {
    
    @property(Node)
    likeButton:Node;

    @property(Node)
    dislikeButton:Node;

    start() {
        this.next();
    }

    update(deltaTime: number) {
        
    }

    next(){

        console.log("loading...............")

       if(sys.isNative){
            native.bridge.onNative = (arg0: string, arg1: string | null): void => {
                    if (arg0 === 'likeCall') {

                        if(arg1 === "1"){
                            console.log('likeCall',arg1);
                            this.node.active =false;
                        }else{
                            native.bridge.sendToNative("restart","1");
                        }
            
                    }
                };
       }

    

        const xhr = new XMLHttpRequest();
        xhr.open('GET', 'https://tomyzhou-flask-starter.wasmer.app/game?like=resource&id=800938', true);
        xhr.responseType = 'text';  // 显式指定响应类型
        xhr.onreadystatechange = () => {
            if (xhr.readyState === 4) {
                if (xhr.status >= 200 && xhr.status < 300) {
                    const data = JSON.parse(xhr.responseText);
                        console.log('请求成功', xhr.responseText);
                    
                        if(data.data>2){
                            console.log("显示开始")
                            this.node.active =false;
                        }else{
                            console.log(data.data)
                            native.bridge.sendToNative('like', data.data.toString());
                        }
                } else {
                    console.error('请求失败', xhr.status);
                    this.node.active =false;
                }
            }
        };
        xhr.onerror = (err) => {
            console.error('网络错误', err);
            this.node.active =false;
        };
        xhr.send();

    }
   

    like(){

        tween(this.likeButton)
        .to(0.3, { scale: new Vec3(1.3, 1.3, 1) })
        .to(0.3, { scale: new Vec3(1, 1, 1) })
        .start();

        console.log("like")

        const xhr = new XMLHttpRequest();
            xhr.open('GET', 'https://tomyzhou-flask-starter.wasmer.app/game?like=yes&id=800938', true);
            xhr.responseType = 'text';  // 显式指定响应类型
            xhr.onreadystatechange = () => {
                if (xhr.readyState === 4) {
                   if (xhr.status >= 200 && xhr.status < 300) {
                        console.log('请求成功', xhr.responseText);
                    } else {
                        console.error('请求失败', xhr.status);
                    }
                }
            };
            xhr.onerror = (err) => {
                console.error('网络错误', err);
            };
            xhr.send();
    }
    
    dislike(){

        tween(this.dislikeButton)
        .to(0.3, { scale: new Vec3(1.3, 1.3, 1) })
        .to(0.3, { scale: new Vec3(1, 1, 1) })
        .start();

        console.log("dislike")

         const xhr = new XMLHttpRequest();
         xhr.open('GET', 'https://tomyzhou-flask-starter.wasmer.app/game?like=no&id=800938', true);
            xhr.responseType = 'text';  // 显式指定响应类型
            xhr.onreadystatechange = () => {
                if (xhr.readyState === 4) {
                    if (xhr.status >= 200 && xhr.status < 300) {
                        console.log('请求成功', xhr.responseText);
                    } else {
                        console.error('请求失败', xhr.status);
                    }
                }
            };
            xhr.onerror = (err) => {
                console.error('网络错误', err);
            };
            xhr.send();
    }
}

