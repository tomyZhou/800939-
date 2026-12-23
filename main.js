(function () { //不管设置加载目录是哪一个，比如applicatioin，重启的时候还是会调用最外层的main.js文件，所以重要逻辑要放在这里面。
    if (typeof window.jsb === 'object') {
       let filePath = jsb.fileUtils.getWritablePath() + "example.txt";

       console.info("xxxxxxxxxxxxmmmmmmmmmmmmmmm"+filePath);

       if(jsb.fileUtils.isFileExist(filePath)){ //前面的开关都打开了，下一步判断。
                var hotUpdateSearchPaths = localStorage.getItem('HotUpdateSearchPaths');
                if (hotUpdateSearchPaths) { //metadata将大厅下载好了，可能是放在这些目录下。设置path:/data/user/0/com.pwbwngz.dawanof/files/30/remotePath/,/data/user/0/com.pwbwngz.dawanof/files/30/remotePath/,@assets/assets/resources/native/1f/,@assets/application/,@assets/data/,@assets/Resources/,@assets/
                   console.info("xxxxxxxxxxxxxxxxkkkkkkkkk")
                   var paths = JSON.parse(hotUpdateSearchPaths);

                   console.info("xxxxxxxxxx 设置path:"+paths)
                   jsb.fileUtils.setSearchPaths(paths); //设置大厅加载路径
                }else{ //首次就是去加载metadata下载大厅引导项目。
                    console.info("xxxxxxxxxx 去到data application")
                    jsb.fileUtils.addSearchPath("application/",true);
                }
       }else{ //前面开关没有打开，直接打开小游戏
             console.error("xxxxxxxxx aaa");
             jsb.fileUtils.addSearchPath("",true);
        }
    }
}
)();

// SystemJS support.
window.self = window;
require("src/system.bundle.js");

const importMapJson = jsb.fileUtils.getStringFromFile("src/import-map.json");
const importMap = JSON.parse(importMapJson);
System.warmup({
    importMap,
    importMapUrl: 'src/import-map.json',
    defaultHandler: (urlNoSchema) => {
        require(urlNoSchema.startsWith('/') ? urlNoSchema.substr(1) : urlNoSchema);
    },
});

System.import('./src/application.js')
.then(({ Application }) => {
    return new Application();
}).then((application) => {
    return System.import('cc').then((cc) => {
        require('jsb-adapter/engine-adapter.js');
        return application.init(cc);
    }).then(() => {
        return application.start();
    });
}).catch((err) => {
    console.error(err.toString() + ', stack: ' + err.stack);
});
