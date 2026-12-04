package edu.course.controller;

import edu.course.util.CaptchaGenerator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

/** 图形验证码：生成 4 位码存入 Session，返回 PNG 图片。 */
@WebServlet("/api/captcha")
public final class CaptchaServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String code = CaptchaGenerator.randomCode(4);
        HttpSession session = req.getSession(true);
        session.setAttribute("captcha", code);

        BufferedImage image = CaptchaGenerator.render(code, 120, 40);
        resp.setContentType("image/png");
        resp.setHeader("Cache-Control", "no-store");
        ImageIO.write(image, "png", resp.getOutputStream());
    }
}
