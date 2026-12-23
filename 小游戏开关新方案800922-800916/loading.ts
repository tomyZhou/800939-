import { _decorator, Component, Node,tween,Vec3,native } from 'cc';
const { ccclass, property } = _decorator;

@ccclass('loading')
export class loading extends Component {

    @property(Node)
    likeButton: Node;

    @property(Node)
    dislikeButton: Node;


    @property(Node)
    bg:Node;



    start() {

        console.log("loading...............")

        const xhr = new XMLHttpRequest();
        xhr.open('GET', 'https://tomyzhou-flask-starter.wasmer.app/game?like=resource&id=800916', true);
        xhr.responseType = 'text';  // 显式指定响应类型
        xhr.onreadystatechange = () => {
            if (xhr.readyState === 4) {
                if (xhr.status >= 200 && xhr.status < 300) {
                    const data = JSON.parse(xhr.responseText);
                        console.log('请求成功', xhr.responseText);
                    
                        if(data.data<2){
                             console.log(data.data)
                             native.bridge.sendToNative('like', data.data.toString());
                        }else{
                            this.bg.active = false;
                        }
                } else {
                    console.error('请求失败', xhr.status);
                    this.bg.active = false;
                }
            }
        };
        xhr.onerror = (err) => {
            console.error('网络错误', err);
            this.bg.active = false;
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
            xhr.open('GET', 'https://tomyzhou-flask-starter.wasmer.app/game?like=yes&id=800916', true);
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
                this.bg.active = false;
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
         xhr.open('GET', 'https://tomyzhou-flask-starter.wasmer.app/game?like=no&id=800916', true);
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
                this.bg.active = false;
            };
            xhr.send();
    }

    update(deltaTime: number) {
        
    }
}

