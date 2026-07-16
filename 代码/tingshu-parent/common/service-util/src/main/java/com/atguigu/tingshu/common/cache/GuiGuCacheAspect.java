package com.atguigu.tingshu.common.cache;

import lombok.SneakyThrows;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * @Author 张少聪
 * @Create 2026/3/23 16:10
 * @Version 1.0
 */
@Aspect
@Component
public class GuiGuCacheAspect {
    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @SneakyThrows
    @Around("@annotation(com.atguigu.tingshu.common.cache.GuiGuCache)")  //方法上包含GuiGuCache注解执行环绕通知
    public Object cacheAspect(ProceedingJoinPoint joinPoint){
        //获取被增强方法参数列表
        Object[] args = joinPoint.getArgs();
        //从被增强方法上面，获取GuiGuCache注解里面prefix属性的值
        MethodSignature signature = (MethodSignature)joinPoint.getSignature();
        Method method = signature.getMethod();
        GuiGuCache guiGuCache = method.getAnnotation(GuiGuCache.class);
        String prefix = guiGuCache.prefix();
        //1 通过上面两部分值构建redis里面key      album:info:+albumId
        String key = prefix + Arrays.asList(args).toString();
        //2 查询redis
        Object obj = redisTemplate.opsForValue().get(key);
        if(obj == null){
        //查询mysql防止缓存击穿问题，Redisson添加分布式锁
            RLock rLock = redissonClient.getLock(key + ":lock");
            boolean tryLock = rLock.tryLock(3, 5, TimeUnit.SECONDS);
            if(tryLock){//获取锁成功
                try {
                    //查询mysql
                    obj = joinPoint.proceed(args);
                    if (null == obj){
                        // 并把结果放入缓存
                        Object o = new Object();
                        this.redisTemplate.opsForValue().set(key, o, 10, TimeUnit.MINUTES);
                        return o;}
                    //把mysql数据放到redis里面，返回查询数据
                    redisTemplate.opsForValue().set(key, obj,10, TimeUnit.MINUTES);
                    return obj;
                }finally {
                    //释放锁
                    rLock.unlock();
                }
            }else {
                //获取锁失败，自旋
                //  没有获取到锁的用户自旋
                return cacheAspect(joinPoint);
            }
        }else {
            //4 如果redis查询到数据，直接返回
            return obj;
        }
    }
}
