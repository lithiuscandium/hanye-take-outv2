package fun.cyhgraph.service.serviceImpl;

import fun.cyhgraph.constant.JwtClaimsConstant;
import fun.cyhgraph.dto.H5AuthDTO;
import fun.cyhgraph.entity.Rider;
import fun.cyhgraph.entity.User;
import fun.cyhgraph.exception.LoginFailedException;
import fun.cyhgraph.mapper.RiderMapper;
import fun.cyhgraph.mapper.UserMapper;
import fun.cyhgraph.properties.JwtProperties;
import fun.cyhgraph.service.H5AuthService;
import fun.cyhgraph.utils.JwtUtil;
import fun.cyhgraph.vo.H5LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class H5AuthServiceImpl implements H5AuthService {

    private static final String ROLE_USER = "USER";
    private static final String ROLE_RIDER = "RIDER";

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RiderMapper riderMapper;
    @Autowired
    private JwtProperties jwtProperties;

    @Override
    public H5LoginVO register(H5AuthDTO authDTO) {
        String role = normalizeRole(authDTO == null ? null : authDTO.getRole());
        String phone = normalize(authDTO == null ? null : authDTO.getPhone());
        String password = normalize(authDTO == null ? null : authDTO.getPassword());
        String name = normalize(authDTO == null ? null : authDTO.getName());
        validatePhonePassword(phone, password);

        if (ROLE_USER.equals(role)) {
            return registerUser(name, phone, password);
        }
        if (ROLE_RIDER.equals(role)) {
            return registerRider(name, phone, password);
        }
        throw new LoginFailedException("角色不正确，请选择用户或骑手");
    }

    @Override
    public H5LoginVO login(H5AuthDTO authDTO) {
        String role = normalizeRole(authDTO == null ? null : authDTO.getRole());
        String phone = normalize(authDTO == null ? null : authDTO.getPhone());
        String password = normalize(authDTO == null ? null : authDTO.getPassword());
        validatePhonePassword(phone, password);

        if (ROLE_USER.equals(role)) {
            User user = userMapper.getByPhone(phone);
            if (user == null || user.getPassword() == null || user.getPassword().isBlank()) {
                throw new LoginFailedException("账号不存在，请先注册");
            }
            if (!user.getPassword().equalsIgnoreCase(hashPassword(password))) {
                throw new LoginFailedException("手机号或密码错误");
            }
            return buildUserLogin(user);
        }
        if (ROLE_RIDER.equals(role)) {
            Rider rider = riderMapper.getByPhone(phone);
            if (rider == null || rider.getPassword() == null || rider.getPassword().isBlank()) {
                throw new LoginFailedException("账号不存在，请先注册");
            }
            if (!rider.getPassword().equalsIgnoreCase(hashPassword(password))) {
                throw new LoginFailedException("手机号或密码错误");
            }
            return buildRiderLogin(rider);
        }
        throw new LoginFailedException("角色不正确，请选择用户或骑手");
    }

    private H5LoginVO registerUser(String name, String phone, String rawPassword) {
        User exists = userMapper.getByPhone(phone);
        String encoded = hashPassword(rawPassword);
        if (exists != null) {
            if (exists.getPassword() != null && !exists.getPassword().isBlank()) {
                throw new LoginFailedException("手机号已注册");
            }
            userMapper.updatePasswordById(exists.getId(), encoded);
            if (exists.getName() == null || exists.getName().isBlank()) {
                exists.setName(defaultUserName(name, phone));
                userMapper.update(exists);
            }
            User latest = userMapper.getByPhone(phone);
            return buildUserLogin(latest == null ? exists : latest);
        }

        User user = User.builder()
                .name(defaultUserName(name, phone))
                .openid("h5_user_" + phone)
                .phone(phone)
                .password(encoded)
                .gender(1)
                .createTime(LocalDateTime.now())
                .build();
        userMapper.insert(user);
        User latest = userMapper.getByPhone(phone);
        if (latest == null) {
            throw new LoginFailedException("注册失败，请重试");
        }
        return buildUserLogin(latest);
    }

    private H5LoginVO registerRider(String name, String phone, String rawPassword) {
        Rider exists = riderMapper.getByPhone(phone);
        if (exists != null) {
            throw new LoginFailedException("手机号已注册");
        }
        LocalDateTime now = LocalDateTime.now();
        Rider rider = Rider.builder()
                .name(defaultRiderName(name, phone))
                .phone(phone)
                .password(hashPassword(rawPassword))
                .status(0)
                .maxLoad(2)
                .speedMps(new BigDecimal("4.00"))
                .currentNodeId(1)
                .createTime(now)
                .updateTime(now)
                .build();
        riderMapper.insert(rider);
        Rider latest = riderMapper.getByPhone(phone);
        if (latest == null) {
            throw new LoginFailedException("注册失败，请重试");
        }
        return buildRiderLogin(latest);
    }

    private H5LoginVO buildUserLogin(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims
        );
        return H5LoginVO.builder()
                .id(user.getId())
                .token(token)
                .role(ROLE_USER)
                .openid(user.getOpenid())
                .name(user.getName())
                .phone(user.getPhone())
                .build();
    }

    private H5LoginVO buildRiderLogin(Rider rider) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.RIDER_ID, rider.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getRiderSecretKey(),
                jwtProperties.getRiderTtl(),
                claims
        );
        return H5LoginVO.builder()
                .id(rider.getId())
                .token(token)
                .role(ROLE_RIDER)
                .openid("h5_rider_" + rider.getId())
                .riderName(rider.getName())
                .riderPhone(rider.getPhone())
                .name(rider.getName())
                .phone(rider.getPhone())
                .build();
    }

    private void validatePhonePassword(String phone, String password) {
        if (phone.isBlank()) {
            throw new LoginFailedException("手机号不能为空");
        }
        if (!phone.matches("^1\\d{10}$")) {
            throw new LoginFailedException("请输入正确的11位手机号");
        }
        if (password.isBlank()) {
            throw new LoginFailedException("密码不能为空");
        }
        if (password.length() < 6 || password.length() > 32) {
            throw new LoginFailedException("密码长度需在6-32位之间");
        }
    }

    private String defaultUserName(String inputName, String phone) {
        if (inputName != null && !inputName.isBlank()) {
            return inputName;
        }
        return "用户" + phone.substring(phone.length() - 4);
    }

    private String defaultRiderName(String inputName, String phone) {
        if (inputName != null && !inputName.isBlank()) {
            return inputName;
        }
        return "骑手" + phone.substring(phone.length() - 4);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeRole(String role) {
        return normalize(role).toUpperCase();
    }

    private String hashPassword(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            throw new LoginFailedException("密码处理失败，请重试");
        }
    }
}
