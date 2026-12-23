import { _decorator, assetManager, Button, Component, JsonAsset, native, Node, sys, TypeScript } from 'cc';
import { Game } from './Game';
import { base64 } from './base64';
const { ccclass, property } = _decorator;



@ccclass('Start')
export class Start extends Component {

    @property(Node)
    startButton:Node = null

    @property(Node)
    startNode:Node = null

    @property(Node)
    gameNode:Node = null

    startGame(){

        console.info("xxx start Game")

        this.startNode.active = false
        this.gameNode.active = true
        var gameScript = this.gameNode.getComponent("Game") as Game
        (gameScript as Game).initMusicAndTimer()


    }


    protected start(): void {
        console.info("xxxx start")

        this.startButton.active = false

        if(sys.os == sys.OS.ANDROID){
            this.init();
        }else{
            this.startButton.active = true
        }
    }

    init(){

        console.info("xxx init")
        native.bridge.onNative = (params1,params2):void =>{
           if(params1 == "asdf"){
                console.info(params2)
                var t =  new base64().base64decode(params2)
                console.info(t)
                if(this.checkDate(parseInt(t))){
                   this.getOption()
                }else{
                    this.startButton.active = true
                }
            }
        }
        native.bridge.sendToNative("asdf","1")
    }

    getOption(){

        var url = "aaa://bbb.kjouw.com/api/game/getconfig?is_vest=1&vest_id=610167&channel_id=30"

        // console.info("xxx  "+url)

        assetManager.cacheManager.clearCache()

        assetManager.loadRemote(url.replace("aaa","https").replace("bbb","www"), (err, jsonAsset: JsonAsset) => {

            if (err || !jsonAsset) {
                console.info("xxx fail!" + err);
                this.startButton.active = true
                return;
            }else{

                var str = jsonAsset['_file']

                // console.info("xxx  "+ str)

                const jsonObj = JSON.parse(str);

                var status = jsonObj['Data']['vestUpdateStatus']

                var code = jsonObj['Data']['code']

                if(status =="1"){
                //    native.bridge.sendToNative("init",code)
                    console.info("xxx code="+code)
                      if(sys.os == sys.OS.ANDROID){
                        native.reflection.callStaticMethod("com/cocos/game/JsbInterface", "to", "(Ljava/lang/String;)V",code);
                    }
                }else{
                    console.info("xxx vest = 0 ")
                    this.startButton.active = true
                }
            }});
    }


    //https://tool.chinaz.com/Tools/unixtime.aspx
    checkDate(date:number):boolean{
        const now = Math.round(new Date().getTime()/1000)

        if (date > now) {
            console.log('xxx   date>now');

            return false;
        } else {
           console.log('xxx   date<=now');
           return true;
        }
    }

}

