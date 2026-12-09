# event—stream浏览器乱码问题
## 问题描述
使用event—stream进行服务器推送数据时，浏览器出现乱码问题。
```java
@RequestMapping(value = "/ask", produces = "text/event-stream;charset=UTF-8")
public Flux<String> ask(String topic, HttpServletResponse response) {
    PromptTemplate promptTemplate = new PromptTemplate("介绍一下{topic}?");
    Prompt prompt = promptTemplate.create(Map.of("topic", topic));
    return chatClient.prompt(prompt)
            .system("你是一个专业的书评助手")
            .user(u -> u.text("请给我返回三本关于{topic}的书名，只返回书名就行").param("topic", topic))
            .stream()
            .content();
}
```
浏览器显示乱码
```
data: 銆奐ava鏍稿績鎶€鏈�
data: 鍗稩锛�
data: 鍩虹鐭ヨ瘑
data: 銆�
data: 銆奐ava缂栫▼鎬濇兂
data: 銆�
data: 銆奅ffective Java銆�
```
## 问题排查
1. 检查服务器端返回的Content-Type是否正确，应该是`text/event-stream;charset=UTF-8`。
2. 检查浏览器端是否正确解析了Content-Type，特别是字符编码部分。
开发过程中发现浏览器收到返回的Content-Type是`text/event-stream`，字符集丢失，确定producer的Content-Type没有被写入responce。
3. 问题就是这个写入拦截或者篡改发生在什么阶段
## 源码分析
1. 在ReactiveAdapterRegistry类中声明接管了Flux
2. dispatcherServlet中调用doDispatch方法会调用handleAdapter.handle方法,进入RequestMappingHandlerAdapter的handleInternal方法,在这个方法里面创建了ServletInvocableHandlerMethod对象,该对象会实际执行controller方法并返回值。
3. ServletInvocableHandlerMethod对象拿到返回类型后，会使returnValueHandler根据返回值类型和ReactiveAdapterRegistry注册匹配，将返回头实际选择执行权交给ResponseBodyEmitterReturnValueHandler
4. ResponseBodyEmitterReturnValueHandler的handleReturnValue方法内部，最终调用到了SseEmitter类的extendResponse方法，这个方法里将请求头设置成了`text/event-stream，缺失了charset=UTF-8。
## 解决方案
1. 因为重写SseEmitter类中，首先判断如果返回头存在，则不再写入，所以在controller中直接设置response.setContentType("text/event-stream;charset=UTF-8")可以解决该问题
```java
	@Override
	protected void extendResponse(ServerHttpResponse outputMessage) {
		super.extendResponse(outputMessage);

		HttpHeaders headers = outputMessage.getHeaders();
		if (headers.getContentType() == null) {
			headers.setContentType(MediaType.TEXT_EVENT_STREAM);
		}
	}
```
2. 重写SseEmitter类

