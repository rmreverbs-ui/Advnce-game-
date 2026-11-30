extends Control

@onready var play_btn: Button = $CenterBox/Card/VBox/PlayButton
@onready var daily_btn: Button = $CenterBox/Card/VBox/DailyButton
@onready var stats_label: Label = $CenterBox/Card/VBox/StatsLabel
@onready var daily_popup: PanelContainer = $DailyPopup
@onready var daily_info: Label = $DailyPopup/VBox/InfoLabel
@onready var claim_btn: Button = $DailyPopup/VBox/ClaimButton

func _ready() -> void:
	_refresh_ui()
	var status := GameManager.evaluate_daily_reward()
	daily_popup.visible = bool(status["claimable"])

	play_btn.pressed.connect(_on_play)
	daily_btn.pressed.connect(func():
		AudioManager.play_click()
		_refresh_ui()
		daily_popup.visible = true
	)
	claim_btn.pressed.connect(_on_claim_daily)
	$DailyPopup/VBox/CloseButton.pressed.connect(func():
		AudioManager.play_click()
		daily_popup.visible = false
	)
	$CenterBox/Card/VBox/LevelsButton.pressed.connect(_on_levels)
	$CenterBox/Card/VBox/SettingsButton.pressed.connect(_on_settings)

func _process(_delta: float) -> void:
	_refresh_daily_text()

func _refresh_ui() -> void:
	if GameManager.unlocked_level > 1:
		play_btn.text = "Continue Lv.%d" % GameManager.unlocked_level
	stats_label.text = "Stars: %d/30 | Coins: %d | Shields: %d | Boots: %d | Magnets: %d" % [
		GameManager.get_total_stars(), GameManager.total_coins,
		GameManager.shield_count, GameManager.boots_count, GameManager.magnet_count
	]
	_refresh_daily_text()

func _refresh_daily_text() -> void:
	var status := GameManager.evaluate_daily_reward()
	if status["claimable"]:
		daily_btn.text = "Claim Daily Gift! (Day %d)" % int(status["day"])
		daily_info.text = "Day %d Reward Ready:\n%s" % [int(status["day"]), status["tier"]["label"]]
		claim_btn.visible = true
	else:
		var rem := int(status["remaining"])
		var h := rem / 3600
		var m := (rem % 3600) / 60
		var s := rem % 60
		var cd := "%02dh %02dm %02ds" % [h, m, s]
		daily_btn.text = "Daily Gift (%s)" % cd
		daily_info.text = "Next Daily Gift (Day %d) in %s\nReward: %s" % [
			int(status["day"]), cd, status["tier"]["label"]
		]
		claim_btn.visible = false

func _on_claim_daily() -> void:
	var claimed := GameManager.claim_daily_reward()
	if not claimed.is_empty():
		AudioManager.play_victory()
		_refresh_ui()
		daily_info.text = "Claimed Day %d!\n%s" % [int(claimed["day"]), claimed["label"]]

func _on_play() -> void:
	AudioManager.play_click()
	GameManager.current_level = GameManager.unlocked_level
	get_tree().change_scene_to_file("res://scenes/game_level.tscn")

func _on_levels() -> void:
	AudioManager.play_click()
	get_tree().change_scene_to_file("res://scenes/level_select.tscn")

func _on_settings() -> void:
	AudioManager.play_click()
	get_tree().change_scene_to_file("res://scenes/settings_menu.tscn")
