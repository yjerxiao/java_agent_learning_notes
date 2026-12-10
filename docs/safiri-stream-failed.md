# safiri浏览器流输出显示失败
## 问题描述
safiri浏览器不能流输出，会将文本一下输出，而不是逐行输出。
```java
    @RequestMapping(value = "/ask2", produces = "text/html;charset=UTF-8")
    public Flux<String> ask2(String question){
        return chatClient1.prompt()
                .user(question)
                .stream()
                .content();
    }
```
## 问题分析
1. 切换为chrome浏览器后，可以正常分段输出。在终端curl也能正常输出。
2. safiri浏览器对流输出的处理方式与chrome浏览器不同，safiri浏览器会将所有内容先缓存，等缓存满后再进行输出。让模型强制输出3000字，safiri浏览器在缓冲后可以正常流输出。
