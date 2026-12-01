package com.medirecord.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

public static String encriptar(String password) {
return BCrypt.hashpw(password, BCrypt.gensalt());
}

public static boolean verificar(String password, String passwordHash) {
return BCrypt.checkpw(password, passwordHash);
}
}