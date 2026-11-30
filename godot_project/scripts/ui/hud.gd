extends CanvasLayer

@onready var hearts_label: Label = $TopBar/HeartsLabel
@onready var level_label: Label = $TopBar/LevelLabel
@onready var stats_label: Label = $TopBar/StatsLabel
@onready var pause_btn: Button = $TopBar/PauseButton

@onready var shield_btn: Button = $PowerUpBar/ShieldButton
@onready var boots_btn: Button = $PowerUpBar/BootsButton
@onready var magnet_btn: Button = $PowerUpBar/MagnetButton

@onready var left_btn: Button = $TouchControls/LeftButton
@onready var right_btn: Button = $TouchControls/RightButton
@onready var jump_btn: Button = $TouchControls/JumpButton

@onready var pause_panel: PanelContainer = $PauseOverlay
@onready var complete_panel: PanelContainer = $CompleteOverlay
@onready var complete_info: Label = $CompleteOverlay/VBox/InfoLabel
@onready var next_btn: Button = $CompleteOverlay/VBox/NextButton
@onready var game_over_panel: PanelContainer = $GameOverOverlay

var _player: CharacterBody2D

func _ready() -> void:
	process_mode = Node.PROCESS_MODE_ALWAYS
	pause_panel.visible = false
	complete_panel.visible = false
	game_over_panel.visible = false

	pause_btn.pressed.connect(_toggle_pause)
	$PauseOverlay/VBox/ResumeButton.pressed.connect(_toggle_pause)
	$PauseOverlay/VBox/RestartButton.pressed.connect(_restart_level)
	$PauseOverlay/VBox/LevelsButton.pressed.connect(_go_level_select)
	$PauseOverlay/VBox/MenuButton.pressed.connect(_go_main_menu)

	next_btn.pressed.connect(_on_next_level)
	$CompleteOverlay/VBox/ReplayButton.pressed.connect(_restart_level)
	$CompleteOverlay/VBox/LevelsButton.pressed.connect(_go_level_select)

	$GameOverOverlay/VBox/RetryButton.pressed.connect(_restart_level)
	$GameOverOverlay/VBox/LevelsButton.pressed.connect(_go_level_select)

	shield_btn.pressed.connect(func(): if _player: _player.activate_powerup("shield"))
	boots_btn.pressed.connect(func(): if _player: _player.activate_powerup("boots"))
	magnet_btn.pressed.connect(func(): if _player: _player.activate_powerup("magnet"))

	left_btn.button_down.connect(func(): if _player: _player.touch_left = true)
	left_btn.button_up.connect(func(): if _player: _player.touch_left = false)
	right_btn.button_down.connect(func(): if _player: _player.touch_right = true)
	right_btn.button_up.connect(func(): if _player: _player.touch_right = false)
	jump_btn.button_down.connect(func(): if _player: _player.request_jump())
	jump_btn.button_up.connect(func(): if _player: _player.release_jump())

func _process(_delta: float) -> void:
	if _player == null:
		return
	shield_btn.visible = GameManager.shield_count > 0 or _player.shield_active
	shield_btn.text = "Shield ON" if _player.shield_active else "Shield x%d" % GameManager.shield_count
	boots_btn.visible = GameManager.boots_count > 0 or _player.boots_timer > 0.0
	boots_btn.text = "Boots %ds" % int(_player.boots_timer) if _player.boots_timer > 0.0 else "Boots x%d" % GameManager.boots_count
	magnet_btn.visible = GameManager.magnet_count > 0 or _player.magnet_timer > 0.0
	magnet_btn.text = "Magnet %ds" % int(_player.magnet_timer) if _player.magnet_timer > 0.0 else "Magnet x%d" % GameManager.magnet_count

func setup_level(level_num: int, level_name: String, player_ref: CharacterBody2D) -> void:
	_player = player_ref
	level_label.text = "Lv.%d %s" % [level_num, level_name]
	get_tree().paused = false

func update_hearts(hearts: int, max_hearts: int) -> void:
	var txt := ""
	for i in range(max_hearts):
		txt += "♥ " if i < hearts else "♡ "
	hearts_label.text = txt.strip_edges()

func update_stats(coins: int, stars: int, score: int) -> void:
	stats_label.text = "Coins: %d  |  Stars: %d/3  |  Score: %d" % [coins, stars, score]

func show_level_complete(rating: int, final_score: int, coins: int) -> void:
	complete_info.text = "Stars: %d/3\nCoins: %d   Score: %d" % [rating, coins, final_score]
	next_btn.visible = GameManager.current_level < GameManager.TOTAL_LEVELS
	complete_panel.visible = true

func show_game_over() -> void:
	game_over_panel.visible = true

func _unhandled_input(event: InputEvent) -> void:
	if event.is_action_pressed("pause") and not complete_panel.visible and not game_over_panel.visible:
		_toggle_pause()

func _toggle_pause() -> void:
	AudioManager.play_click()
	var paused := not get_tree().paused
	get_tree().paused = paused
	pause_panel.visible = paused

func _restart_level() -> void:
	AudioManager.play_click()
	get_tree().paused = false
	get_tree().reload_current_scene()

func _on_next_level() -> void:
	AudioManager.play_click()
	get_tree().paused = false
	GameManager.current_level = mini(GameManager.current_level + 1, GameManager.TOTAL_LEVELS)
	get_tree().reload_current_scene()

func _go_level_select() -> void:
	AudioManager.play_click()
	get_tree().paused = false
	get_tree().change_scene_to_file("res://scenes/level_select.tscn")

func _go_main_menu() -> void:
	AudioManager.play_click()
	get_tree().paused = false
	get_tree().change_scene_to_file("res://scenes/main_menu.tscn")
