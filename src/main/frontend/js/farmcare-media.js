window.farmcareMedia = (function () {
    let cameraStream = null;
    let micStream = null;
    let mediaRecorder = null;
    let recordedChunks = [];
    let audioContext = null;
    let analyser = null;
    let animFrameId = null;
    let activeRecognition = null;
    let browserTranscript = "";
    let currentAudio = null;
    let lastTtsPayload = null;

    function stopTracks(stream) {
        if (stream) {
            stream.getTracks().forEach(t => t.stop());
        }
    }

    async function startCamera(videoEl, component) {
        stopCamera();
        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
            component.$server.onCameraError("Camera API is not supported in this browser or requires HTTPS / localhost.");
            return;
        }
        try {
            cameraStream = await navigator.mediaDevices.getUserMedia({
                video: { facingMode: { ideal: "environment" }, width: { ideal: 1280 }, height: { ideal: 720 } },
                audio: false
            });
            videoEl.srcObject = cameraStream;
            await videoEl.play();
            component.$server.onCameraReady();
        } catch (err) {
            let msg = "Unable to open camera.";
            if (err && err.name === "NotAllowedError") {
                msg = "Camera permission was denied. Please allow camera access in your browser settings or upload a photo instead.";
            } else if (err && err.name === "NotFoundError") {
                msg = "No camera device was detected on this device. Please upload a photo instead.";
            }
            component.$server.onCameraError(msg);
        }
    }

    function capturePhoto(videoEl, component) {
        if (!videoEl || !videoEl.videoWidth) {
            component.$server.onCameraError("Camera preview is not ready yet.");
            return;
        }
        const maxWidth = 1280;
        const scale = Math.min(1, maxWidth / videoEl.videoWidth);
        const canvas = document.createElement("canvas");
        canvas.width = Math.round(videoEl.videoWidth * scale);
        canvas.height = Math.round(videoEl.videoHeight * scale);
        const ctx = canvas.getContext("2d");
        ctx.drawImage(videoEl, 0, 0, canvas.width, canvas.height);
        const dataUrl = canvas.toDataURL("image/jpeg", 0.88);
        stopCamera(videoEl);
        component.$server.onPhotoCaptured(dataUrl);
    }

    function stopCamera(videoEl) {
        stopTracks(cameraStream);
        cameraStream = null;
        if (videoEl) {
            videoEl.srcObject = null;
        }
    }

    async function startRecording(component, waveformEl, langCode, autoDetect) {
        stopRecordingCleanup();
        browserTranscript = "";

        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
            component.$server.onMicError("Microphone access is not supported in this browser. Please type your question below.");
            return;
        }
        try {
            micStream = await navigator.mediaDevices.getUserMedia({ audio: true });
            recordedChunks = [];

            const preferredMime = MediaRecorder.isTypeSupported("audio/webm;codecs=opus")
                ? "audio/webm;codecs=opus"
                : (MediaRecorder.isTypeSupported("audio/webm") ? "audio/webm" : "");
            mediaRecorder = preferredMime ? new MediaRecorder(micStream, { mimeType: preferredMime }) : new MediaRecorder(micStream);

            mediaRecorder.ondataavailable = (e) => {
                if (e.data && e.data.size > 0) {
                    recordedChunks.push(e.data);
                }
            };

            mediaRecorder.onstop = () => {
                const mime = mediaRecorder.mimeType || "audio/webm";
                const blob = new Blob(recordedChunks, { type: mime });
                const reader = new FileReader();
                reader.onloadend = () => {
                    const result = reader.result || "";
                    const base64 = result.includes(",") ? result.split(",")[1] : result;
                    component.$server.onRecordingComplete(base64, mime, browserTranscript.trim());
                };
                reader.readAsDataURL(blob);
                stopRecordingCleanup();
            };

            mediaRecorder.start(250);
            startWaveform(micStream, waveformEl);
            startBrowserRecognitionLive(component, langCode, autoDetect);
            component.$server.onRecordingStarted();
        } catch (err) {
            stopRecordingCleanup();
            let msg = "Microphone access failed. Please type your question instead.";
            if (err && err.name === "NotAllowedError") {
                msg = "Microphone permission was denied. Allow microphone access or use the text input below.";
            }
            component.$server.onMicError(msg);
        }
    }

    function stopRecording() {
        if (activeRecognition) {
            try { activeRecognition.stop(); } catch (e) {}
            activeRecognition = null;
        }
        if (mediaRecorder && mediaRecorder.state !== "inactive") {
            mediaRecorder.stop();
        } else {
            stopRecordingCleanup();
        }
    }

    function startBrowserRecognitionLive(component, langCode, autoDetect) {
        const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
        if (!SpeechRec) return;
        try {
            activeRecognition = new SpeechRec();
            activeRecognition.continuous = true;
            activeRecognition.interimResults = true;
            if (!autoDetect && langCode) {
                activeRecognition.lang = langCode;
            }
            activeRecognition.onresult = (event) => {
                let full = "";
                for (let i = 0; i < event.results.length; i++) {
                    full += event.results[i][0].transcript + " ";
                }
                browserTranscript = full.trim();
                component.$server.onInterimTranscript(browserTranscript);
            };
            activeRecognition.onerror = () => {};
            activeRecognition.start();
        } catch (e) {
            activeRecognition = null;
        }
    }

    function startWaveform(stream, waveformEl) {
        if (!waveformEl) return;
        const bars = waveformEl.querySelectorAll(".fc-wave-bar");
        try {
            const AudioCtx = window.AudioContext || window.webkitAudioContext;
            audioContext = new AudioCtx();
            const source = audioContext.createMediaStreamSource(stream);
            analyser = audioContext.createAnalyser();
            analyser.fftSize = 64;
            source.connect(analyser);
            const data = new Uint8Array(analyser.frequencyBinCount);

            const draw = () => {
                analyser.getByteFrequencyData(data);
                bars.forEach((bar, idx) => {
                    const v = data[(idx * 2) % data.length] || 12;
                    const h = Math.max(8, Math.min(34, Math.round((v / 255) * 34)));
                    bar.style.height = h + "px";
                });
                animFrameId = requestAnimationFrame(draw);
            };
            draw();
        } catch (e) {}
    }

    function stopRecordingCleanup() {
        if (animFrameId) {
            cancelAnimationFrame(animFrameId);
            animFrameId = null;
        }
        if (audioContext) {
            try { audioContext.close(); } catch (e) {}
            audioContext = null;
        }
        stopTracks(micStream);
        micStream = null;
    }

    function playAudioBase64(base64, mimeType, textFallback, langCode, component) {
        stopAudio();
        lastTtsPayload = { type: "audio", base64, mimeType, textFallback, langCode };
        try {
            currentAudio = new Audio("data:" + mimeType + ";base64," + base64);
            currentAudio.onplay = () => component.$server.onPlaybackStateChanged("PLAYING");
            currentAudio.onpause = () => {
                if (currentAudio && !currentAudio.ended) {
                    component.$server.onPlaybackStateChanged("PAUSED");
                }
            };
            currentAudio.onended = () => component.$server.onPlaybackStateChanged("IDLE");
            currentAudio.onerror = () => speakBrowserTts(textFallback, langCode, component);
            currentAudio.play();
        } catch (e) {
            speakBrowserTts(textFallback, langCode, component);
        }
    }

    function speakBrowserTts(text, langCode, component) {
        stopAudio();
        lastTtsPayload = { type: "speech", text, langCode };
        if (!("speechSynthesis" in window) || !text) {
            component.$server.onPlaybackStateChanged("IDLE");
            return;
        }
        const utterance = new SpeechSynthesisUtterance(text);
        utterance.lang = langCode || "en-IN";
        const voices = window.speechSynthesis.getVoices();
        if (voices && voices.length) {
            const exact = voices.find(v => v.lang.toLowerCase() === utterance.lang.toLowerCase());
            const prefix = voices.find(v => v.lang.toLowerCase().startsWith(utterance.lang.slice(0, 2).toLowerCase()));
            if (exact) utterance.voice = exact;
            else if (prefix) utterance.voice = prefix;
        }
        utterance.onstart = () => component.$server.onPlaybackStateChanged("PLAYING");
        utterance.onpause = () => component.$server.onPlaybackStateChanged("PAUSED");
        utterance.onresume = () => component.$server.onPlaybackStateChanged("PLAYING");
        utterance.onend = () => component.$server.onPlaybackStateChanged("IDLE");
        utterance.onerror = () => component.$server.onPlaybackStateChanged("IDLE");
        window.speechSynthesis.speak(utterance);
    }

    function pauseAudio(component) {
        if (currentAudio && !currentAudio.paused) {
            currentAudio.pause();
            component.$server.onPlaybackStateChanged("PAUSED");
        } else if ("speechSynthesis" in window && window.speechSynthesis.speaking) {
            window.speechSynthesis.pause();
            component.$server.onPlaybackStateChanged("PAUSED");
        }
    }

    function resumeAudio(component) {
        if (currentAudio && currentAudio.paused) {
            currentAudio.play();
            component.$server.onPlaybackStateChanged("PLAYING");
        } else if ("speechSynthesis" in window && window.speechSynthesis.paused) {
            window.speechSynthesis.resume();
            component.$server.onPlaybackStateChanged("PLAYING");
        }
    }

    function stopAudio(component) {
        if (currentAudio) {
            currentAudio.pause();
            currentAudio.currentTime = 0;
            currentAudio = null;
        }
        if ("speechSynthesis" in window) {
            window.speechSynthesis.cancel();
        }
        if (component && component.$server) {
            component.$server.onPlaybackStateChanged("IDLE");
        }
    }

    function replayLastAudio(component) {
        if (!lastTtsPayload) return;
        if (lastTtsPayload.type === "audio") {
            playAudioBase64(lastTtsPayload.base64, lastTtsPayload.mimeType,
                lastTtsPayload.textFallback, lastTtsPayload.langCode, component);
        } else {
            speakBrowserTts(lastTtsPayload.text, lastTtsPayload.langCode, component);
        }
    }

    return {
        startCamera,
        capturePhoto,
        stopCamera,
        startRecording,
        stopRecording,
        playAudioBase64,
        speakBrowserTts,
        pauseAudio,
        resumeAudio,
        stopAudio,
        replayLastAudio
    };
})();
