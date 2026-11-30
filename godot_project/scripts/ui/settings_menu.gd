extends Control

@onready var music_slider: HSlider = $Center/Panel/VBox/MusicSlider
@onready var sfx_slider: HSlider = $Center/Panel/VBox/SfxSlider

func _ready() -> void:
	music_slider.value = GameManager.music_volume
	sfx_slider.value = GameManager.sfx_volume

	music_slider.value_changed.connect(func(v: float):
		GameManager.music_volume = v
		GameManager.save_progress()
	)
	sfx_slider.value_changed.connect(func(v: float):
		GameManager.sfx_volume = v
		GameManager.save_progress()
	)
	$Center/Panel/VBox/TestButton.pressed.connect(func(): AudioManager.play_star())
	$Center/Panel/VBox/ResetButton.pressed.connect(func():
		AudioManager.play_click()
		GameManager.reset_progress()
	)
	$Center/Panel/VBox/BackButton.pressed.connect(func():
		AudioManager.play_click()
		get_tree().change_scene_to_file("res://scenes/main_menu.tscn")
	)
