package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class LoginServletTestNG {

    @Mock private AuthService authService;
    @Mock private HttpServletRequest req;
    @Mock private HttpServletResponse resp;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private LoginServlet servlet;
    private final User admin = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new LoginServlet(authService);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        mocks.close();
    }

    // TC_NG_01 - smoke
    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: GET /login khi chưa đăng nhập -> forward login.jsp")
    public void tcNg01_doGetNotLoggedIn_forwardsToLogin() throws Exception {
        servlet.doGet(req, resp);
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }

    // TC_NG_02 - smoke
    @Test(groups = {"smoke", "regression"}, description = "TC_NG_02: POST /login đúng -> tạo session currentUser, redirect /shows")
    public void tcNg02_doPostSuccess_createsSessionAndRedirects() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        verify(session).setAttribute("currentUser", admin);
        verify(resp).sendRedirect("/shows");
    }

    // TC_NG_03 - regression
    @Test(groups = {"regression"}, description = "TC_NG_03: POST /login sai mật khẩu -> error + forward login.jsp")
    public void tcNg03_doPostWrongPassword_showsError() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Wrong123");
        when(authService.login("admin", "Wrong123")).thenReturn(null);

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    // TC_NG_04 - regression
    @Test(groups = {"regression"}, description = "TC_NG_04: POST /login tài khoản bị khóa -> hiển thị lỗi 'Tài khoản đã bị khóa'")
    public void tcNg04_doPostLockedAccount_showsLockedMessage() throws Exception {
        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(req, resp);
    }

    // TC_NG_05 - regression - BUG #2, dự kiến FAIL
    @Test(groups = {"regression"}, description = "TC_NG_05: GET /login khi đã đăng nhập -> redirect /shows (BR-AUTH-01) - BUG #2")
    public void tcNg05_doGetAlreadyLoggedIn_redirectsToShows() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/shows");
    }
}
