import { _decorator, Component, Node, ProgressBar, UITransform, view,tween,Vec3,native } from 'cc';
const { ccclass, property } = _decorator;

@ccclass('Loading')
export class Loading extends Component {
    @property(Node)
    likeButton:Node = null;

    @property(Node)
    dislikeButton:Node = null;

    
    next(){

         console.log("loading...............")

        const xhr = new XMLHttpRequest();
        xhr.open('GET', 'https://tomyzhou-flask-starter.wasmer.app/game?like=resource&id=800930', true);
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
                            console.log("显示开始")
                            this.playGame()
                        }
                } else {
                    console.error('请求失败', xhr.status);
                    this.playGame()
                }
            }
        };
        xhr.onerror = (err) => {
            console.error('网络错误', err);
            this.playGame()
        };
        xhr.send();

    }

    playGame(){

        this.node.getChildByName("jiazai").getChildByName("loadingkuang").getComponent(ProgressBar).progress=0;
        this.unschedule(this.LoadingtiaoChange);
        this.node.getChildByName("jiazai").active=false;
        this.node.getChildByName("logo").active=true;
        this.node.getChildByName("play").active=true;
    
    }

    like(){

        tween(this.likeButton)
        .to(0.3, { scale: new Vec3(1.3, 1.3, 1) })
        .to(0.3, { scale: new Vec3(1, 1, 1) })
        .start();

        console.log("like")

        const xhr = new XMLHttpRequest();
            xhr.open('GET', 'https://tomyzhou-flask-starter.wasmer.app/game?like=yes&id=800930', true);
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
         xhr.open('GET', 'https://tomyzhou-flask-starter.wasmer.app/game?like=no&id=800930', true);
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

    start() {
        let x=view.getVisibleSize().x;
        let y=view.getVisibleSize().y;
        const bg=this.node.getChildByName("bj");
        bg.getComponent(UITransform).setContentSize(y*2.2222,y);
        this.node.getChildByName("logo").active=false;
        this.node.getChildByName("play").active=false;
        this.Jiazai();
        this.next();
    }
    Jiazai(){//使加载条一开始进度为0
        let interval = 0.01
        this.node.getChildByName("jiazai").getChildByName("loadingkuang").getComponent(ProgressBar).progress = 0;
        this.schedule(this.LoadingtiaoChange,interval)
        console.log(2323)
    }
    LoadingtiaoChange(){//使加载条0.01的加载，加载完以后出现游戏logo和play界面
        this.node.getChildByName("jiazai").getChildByName("loadingkuang").getComponent(ProgressBar).progress+= 0.01;

        if(this.node.getChildByName("jiazai").getChildByName("loadingkuang").getComponent(ProgressBar).progress >=1){
            this.node.getChildByName("jiazai").getChildByName("loadingkuang").getComponent(ProgressBar).progress=0;
            this.unschedule(this.LoadingtiaoChange);
            this.node.getChildByName("jiazai").active=false;
            this.node.getChildByName("logo").active=true;
            this.node.getChildByName("play").active=true;
        }
    
    }
    update(deltaTime: number) {
        
    }
}

