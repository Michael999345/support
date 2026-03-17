package org.example.support2.Controller;

import org.example.support2.Entity.User;
import org.springframework.ui.Model;
import org.example.support2.Entity.Problem;
import org.example.support2.Repository.SupportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class SupportController {

    @Autowired
    private SupportRepository problemRepository;

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        if (session.getAttribute("currentPage") == null) {
            session.setAttribute("currentPage", "User");
        }

        String currentPage = (String) session.getAttribute("currentPage");
        System.out.println("=== Текущая страница: " + currentPage + " ===");

        // Всегда загружаем проблемы, для отладки
        List<Problem> problems = problemRepository.findAll();
        System.out.println("Всего проблем в БД: " + problems.size());

        if ("Administrator".equals(currentPage)) {
            model.addAttribute("problems", problems);
            System.out.println("Передано в модель: " + problems.size() + " проблем");
            return "Administrator";
        } else {
            model.addAttribute("problems", problems); // для User тоже
            return "User";
        }
    }

    @GetMapping("/switch")
    public String switchPage(HttpSession session) {
        String currentPage = (String) session.getAttribute("currentPage");

        // Логирование для отладки
        System.out.println("Переключение с: " + currentPage);

        if ("User".equals(currentPage)) {
            session.setAttribute("currentPage", "Administrator");
            System.out.println("Переключили на: Administrator");
        } else {
            session.setAttribute("currentPage", "User");
            System.out.println("Переключили на: User");
        }


        return "redirect:/";
    }
    @PostMapping("/submit-problem")
    public String submitProblem(@RequestParam String problemText, HttpSession session) {
        System.out.println("=== ОТПРАВКА ПРОБЛЕМЫ ===");
        System.out.println("Текст: " + problemText);

        try {
            Problem problem = new Problem();
            problem.setDescription(problemText);
            problem.setStatus("NEW");
            // createdAt уже установлен в конструкторе Problem

            problemRepository.save(problem);

            System.out.println("УСПЕШНО сохранено! ID: " + problem.getId());
            System.out.println("Пароль: " + session.getAttribute("currentPage"));

        } catch (Exception e) {
            System.out.println("ОШИБКА сохранения: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:/";
    }
    @PostMapping("/admin/respond")
    public String adminRespond(@RequestParam Integer problemId,
                               @RequestParam String response,
                               HttpSession session) {

        Problem problem = problemRepository.findById(problemId).orElse(null);
        if (problem != null) {
            problem.setAdminResponse(response);
            problem.setRespondedAt(LocalDateTime.now());
            problem.setStatus("RESOLVED");
            problemRepository.save(problem);
        }

        return "redirect:/";
    }
}
