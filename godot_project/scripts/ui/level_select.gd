extends Control

@onready var grid: GridContainer = $Margin/VBox/LevelGrid

func _ready() -> void:
	$Margin/VBox/TopRow/BackButton.pressed.connect(_on_back)
	for i in range(1, GameManager.TOTAL_LEVELS + 1):
		var meta := GameManager.get_level_meta(i)
		var unlocked := i <= GameManager.unlocked_level
		var stars := int(GameManager.level_stars.get(i, 0))
		var btn := Button.new()
		btn.custom_minimum_size = Vector2(210, 120)
		btn.disabled = not unlocked
		if unlocked:
			btn.text = "Lv.%d %s\n★ %d/3" % [i, meta["name"], stars]
		else:
			btn.text = "Lv.%d %s\nLocked" % [i, meta["name"]]
		btn.pressed.connect(func():
			AudioManager.play_click()
			GameManager.current_level = i
			get_tree().change_scene_to_file("res://scenes/game_level.tscn")
		)
		grid.add_child(btn)

func _on_back() -> void:
	AudioManager.play_click()
	get_tree().change_scene_to_file("res://scenes/main_menu.tscn")
