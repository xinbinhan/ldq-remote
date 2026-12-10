package com.ldq.rdp.ui.session

import android.view.KeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ldq.rdp.input.AccessoryKeyAction
import com.ldq.rdp.input.AccessoryKeyController
import com.ldq.rdp.input.ComputerKeyboardModifiers
import com.ldq.rdp.input.SoftKeyboardHeldModifiers
import com.ldq.rdp.input.WindowsScancodeMap

private data class ComputerKey(val label: String, val code: Int, val weight: Float = 1f)

@Composable
internal fun ComputerKeyboardPanel(
  controller: AccessoryKeyController,
  heldModifiers: SoftKeyboardHeldModifiers,
  isMacOsHost: Boolean,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val modifiers = remember(controller) { ComputerKeyboardModifiers(controller) }
  var modifierRevision by remember { mutableIntStateOf(0) }
  var numberPad by remember { mutableStateOf(false) }
  DisposableEffect(controller) {
    onDispose {
      modifiers.release()
      controller.releaseAll()
    }
  }
  val releaseModifiers = {
    modifiers.release()
    modifierRevision += 1
  }
  val rows = remember(numberPad, isMacOsHost) { computerKeyboardRows(numberPad, isMacOsHost) }
  val maximumHeight = (LocalConfiguration.current.screenHeightDp * 0.62f).dp
  Surface(modifier = modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
    Column(Modifier.heightIn(max = maximumHeight).padding(horizontal = 5.dp, vertical = 4.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text("电脑全键盘", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
        TextButton(onClick = { releaseModifiers(); numberPad = !numberPad }) {
          Text(if (numberPad) "字母键盘" else "数字小键盘")
        }
        TextButton(onClick = onDismiss) { Text("收起") }
      }
      Text("Ctrl / ${if (isMacOsHost) "Cmd" else "Win"} / Shift 点亮后组合下一键，完成自动释放", fontSize = 10.sp)
      Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        rows.forEach { row ->
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            row.forEach keyLoop@ { item ->
              val scancode = WindowsScancodeMap.fromAndroidKeyCode(item.code) ?: return@keyLoop
              val isModifier = WindowsScancodeMap.isModifier(scancode)
              // Revision invalidates the visual snapshot; key state remains owned by the controller.
              val selected = remember(modifierRevision, item.code, heldModifiers) { modifiers.isSelected(item.code) }
              if (isModifier) {
                androidx.compose.material3.OutlinedButton(
                  onClick = { modifiers.toggle(item.code); modifierRevision += 1 },
                  modifier = Modifier.weight(item.weight).height(38.dp),
                  contentPadding = PaddingValues(0.dp),
                  colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                  ),
                ) { Text(item.label, fontSize = 11.sp, maxLines = 1) }
              } else {
                ImeKeyboardKeyCap(
                  label = item.label,
                  action = AccessoryKeyAction.HardwareKey(scancode),
                  controller = controller,
                  modifier = Modifier.weight(item.weight),
                  fullKeyboard = true,
                  onKeyCompleted = releaseModifiers,
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun computerKeyboardRows(numberPad: Boolean, mac: Boolean): List<List<ComputerKey>> {
  fun key(label: String, code: Int, weight: Float = 1f) = ComputerKey(label, code, weight)
  fun letters(text: String) = text.map { key(it.toString(), KeyEvent.KEYCODE_A + (it - 'A')) }
  val navigation = listOf(
    key("Ins", KeyEvent.KEYCODE_INSERT), key("Home", KeyEvent.KEYCODE_MOVE_HOME),
    key("PgUp", KeyEvent.KEYCODE_PAGE_UP), key("Del", KeyEvent.KEYCODE_FORWARD_DEL),
    key("End", KeyEvent.KEYCODE_MOVE_END), key("PgDn", KeyEvent.KEYCODE_PAGE_DOWN),
    key("←", KeyEvent.KEYCODE_DPAD_LEFT), key("↑", KeyEvent.KEYCODE_DPAD_UP),
    key("↓", KeyEvent.KEYCODE_DPAD_DOWN), key("→", KeyEvent.KEYCODE_DPAD_RIGHT),
  )
  if (numberPad) return listOf(
    listOf(key("Num", KeyEvent.KEYCODE_NUM_LOCK), key("/", KeyEvent.KEYCODE_NUMPAD_DIVIDE), key("*", KeyEvent.KEYCODE_NUMPAD_MULTIPLY), key("−", KeyEvent.KEYCODE_NUMPAD_SUBTRACT)),
    listOf(key("7", KeyEvent.KEYCODE_NUMPAD_7), key("8", KeyEvent.KEYCODE_NUMPAD_8), key("9", KeyEvent.KEYCODE_NUMPAD_9), key("+", KeyEvent.KEYCODE_NUMPAD_ADD)),
    listOf(key("4", KeyEvent.KEYCODE_NUMPAD_4), key("5", KeyEvent.KEYCODE_NUMPAD_5), key("6", KeyEvent.KEYCODE_NUMPAD_6), key("⌫", KeyEvent.KEYCODE_DEL)),
    listOf(key("1", KeyEvent.KEYCODE_NUMPAD_1), key("2", KeyEvent.KEYCODE_NUMPAD_2), key("3", KeyEvent.KEYCODE_NUMPAD_3), key("Enter", KeyEvent.KEYCODE_NUMPAD_ENTER)),
    listOf(key("0", KeyEvent.KEYCODE_NUMPAD_0, 2f), key(".", KeyEvent.KEYCODE_NUMPAD_DOT), key("=", KeyEvent.KEYCODE_NUMPAD_EQUALS)),
    navigation,
  )
  return listOf(
    listOf(key("Esc", KeyEvent.KEYCODE_ESCAPE)) + (0..11).map { key("F${it + 1}", KeyEvent.KEYCODE_F1 + it) },
    listOf(key("`", KeyEvent.KEYCODE_GRAVE)) + "1234567890".map { key(it.toString(), KeyEvent.KEYCODE_0 + (it - '0')) } + listOf(key("−", KeyEvent.KEYCODE_MINUS), key("=", KeyEvent.KEYCODE_EQUALS), key("⌫", KeyEvent.KEYCODE_DEL, 1.5f)),
    listOf(key("Tab", KeyEvent.KEYCODE_TAB, 1.5f)) + letters("QWERTYUIOP") + listOf(key("[", KeyEvent.KEYCODE_LEFT_BRACKET), key("]", KeyEvent.KEYCODE_RIGHT_BRACKET), key("\\", KeyEvent.KEYCODE_BACKSLASH)),
    listOf(key("Caps", KeyEvent.KEYCODE_CAPS_LOCK, 1.6f)) + letters("ASDFGHJKL") + listOf(key(";", KeyEvent.KEYCODE_SEMICOLON), key("'", KeyEvent.KEYCODE_APOSTROPHE), key("Enter", KeyEvent.KEYCODE_ENTER, 1.8f)),
    listOf(key("Shift", KeyEvent.KEYCODE_SHIFT_LEFT, 1.8f)) + letters("ZXCVBNM") + listOf(key(",", KeyEvent.KEYCODE_COMMA), key(".", KeyEvent.KEYCODE_PERIOD), key("/", KeyEvent.KEYCODE_SLASH), key("Shift", KeyEvent.KEYCODE_SHIFT_RIGHT, 1.8f)),
    listOf(key("Ctrl", KeyEvent.KEYCODE_CTRL_LEFT), key(if (mac) "Cmd" else "Win", KeyEvent.KEYCODE_META_LEFT), key(if (mac) "Opt" else "Alt", KeyEvent.KEYCODE_ALT_LEFT), key("空格", KeyEvent.KEYCODE_SPACE, 4f), key(if (mac) "Opt" else "Alt", KeyEvent.KEYCODE_ALT_RIGHT), key(if (mac) "Cmd" else "菜单", if (mac) KeyEvent.KEYCODE_META_RIGHT else KeyEvent.KEYCODE_MENU), key("Ctrl", KeyEvent.KEYCODE_CTRL_RIGHT)),
    navigation,
    listOf(key("PrtSc", KeyEvent.KEYCODE_SYSRQ), key("Scroll Lock", KeyEvent.KEYCODE_SCROLL_LOCK)),
  )
}
