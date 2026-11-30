extends Node

const SAMPLE_RATE := 22050.0

var music_player: AudioStreamPlayer
var music_playback: AudioStreamGeneratorPlayback
var sfx_player: AudioStreamPlayer
var sfx_playback: AudioStreamGeneratorPlayback

var _bgm_phase_m := 0.0
var _bgm_phase_b := 0.0
var _bgm_step := 0
var _bgm_sample_in_step := 0

const MELODY := [523.25, 659.25, 783.99, 659.25, 880.00, 783.99, 659.25, 587.33, 523.25, 587.33, 659.25, 783.99, 659.25, 587.33, 523.25, 0.0]
const BASS := [130.81, 130.81, 196.00, 196.00, 174.61, 174.61, 196.00, 196.00, 110.00, 110.00, 174.61, 174.61, 196.00, 196.00, 130.81, 130.81]

var _active_sfx: Array[Dictionary] = []

func _ready() -> void:
	process_mode = Node.PROCESS_MODE_ALWAYS

	music_player = AudioStreamPlayer.new()
	var m_gen := AudioStreamGenerator.new()
	m_gen.mix_rate = SAMPLE_RATE
	m_gen.buffer_length = 0.15
	music_player.stream = m_gen
	add_child(music_player)
	music_player.play()
	music_playback = music_player.get_stream_playback() as AudioStreamGeneratorPlayback

	sfx_player = AudioStreamPlayer.new()
	var s_gen := AudioStreamGenerator.new()
	s_gen.mix_rate = SAMPLE_RATE
	s_gen.buffer_length = 0.15
	sfx_player.stream = s_gen
	add_child(sfx_player)
	sfx_player.play()
	sfx_playback = sfx_player.get_stream_playback() as AudioStreamGeneratorPlayback

func _process(_delta: float) -> void:
	_fill_music()
	_fill_sfx()

func _fill_music() -> void:
	if music_playback == null:
		return
	var vol: float = GameManager.music_volume * 0.16
	var step_len := int(SAMPLE_RATE * 0.24)
	var frames := music_playback.get_frames_available()
	for i in range(frames):
		if vol <= 0.001:
			music_playback.push_frame(Vector2.ZERO)
		else:
			var fm: float = MELODY[_bgm_step]
			var fb: float = BASS[_bgm_step]
			var t_step := float(_bgm_sample_in_step) / float(step_len)
			var env := minf(t_step * 12.0, 1.0) * minf((1.0 - t_step) * 8.0, 1.0)
			var lead := 0.0
			if fm > 0.0:
				_bgm_phase_m += TAU * fm / SAMPLE_RATE
				lead = sin(_bgm_phase_m) * 0.75 + sin(_bgm_phase_m * 2.0) * 0.2
			_bgm_phase_b += TAU * fb / SAMPLE_RATE
			var bass := sin(_bgm_phase_b) * 0.45
			var s := clampf((lead * 0.6 + bass) * env * vol, -1.0, 1.0)
			music_playback.push_frame(Vector2(s, s))
		_bgm_sample_in_step += 1
		if _bgm_sample_in_step >= step_len:
			_bgm_sample_in_step = 0
			_bgm_step = (_bgm_step + 1) % MELODY.size()

func _fill_sfx() -> void:
	if sfx_playback == null:
		return
	var frames := sfx_playback.get_frames_available()
	var vol: float = GameManager.sfx_volume * 0.35
	for _i in range(frames):
		var mix := 0.0
		for j in range(_active_sfx.size() - 1, -1, -1):
			var item := _active_sfx[j]
			var p: float = float(item["pos"]) / float(item["len"])
			var f: float = lerpf(float(item["f0"]), float(item["f1"]), p)
			item["phase"] = float(item["phase"]) + TAU * f / SAMPLE_RATE
			var env := (1.0 - p)
			mix += sin(float(item["phase"])) * env * vol
			item["pos"] = int(item["pos"]) + 1
			if int(item["pos"]) >= int(item["len"]):
				_active_sfx.remove_at(j)
		mix = clampf(mix, -1.0, 1.0)
		sfx_playback.push_frame(Vector2(mix, mix))

func _queue_tone(f0: float, f1: float, dur: float) -> void:
	_active_sfx.append({
		"f0": f0,
		"f1": f1,
		"len": int(SAMPLE_RATE * dur),
		"pos": 0,
		"phase": 0.0
	})

func play_jump() -> void:
	_queue_tone(290.0, 640.0, 0.13)

func play_land() -> void:
	_queue_tone(150.0, 75.0, 0.07)

func play_coin() -> void:
	_queue_tone(987.77, 1318.51, 0.12)

func play_star() -> void:
	_queue_tone(523.25, 1046.5, 0.24)

func play_checkpoint() -> void:
	_queue_tone(440.0, 659.25, 0.22)

func play_stomp() -> void:
	_queue_tone(440.0, 180.0, 0.12)

func play_hurt() -> void:
	_queue_tone(320.0, 110.0, 0.22)

func play_victory() -> void:
	_queue_tone(523.25, 1046.5, 0.40)

func play_click() -> void:
	_queue_tone(660.0, 820.0, 0.05)
