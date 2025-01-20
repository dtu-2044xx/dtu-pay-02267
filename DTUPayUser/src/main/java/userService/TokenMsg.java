package userService;

import java.util.ArrayList;
import java.util.UUID;

public record TokenMsg(ArrayList<UUID> tokens){}