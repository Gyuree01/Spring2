package com.ksj.demo;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    // 로그인 성공 시 항상 welcome으로 리다이렉트
    @GetMapping("/index")
    public String index() {
        return "redirect:/welcome";
    }

    // 필요하다면 다른 페이지도 welcome 재사용
    @GetMapping("/continue")
    public String continuePage() {
        return "redirect:/welcome";
    }

}