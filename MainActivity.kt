// Button click par ye intent chalayein:
val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
startActivity(intent)

// Aur dusra button "Switch to DropKey":
val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
imm.showInputMethodPicker()
