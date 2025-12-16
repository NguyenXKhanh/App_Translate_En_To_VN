from flask import Flask, request, jsonify
from flask_cors import CORS
import argostranslate.package
import argostranslate.translate

app = Flask(__name__)
CORS(app)

installed_languages = argostranslate.translate.get_installed_languages()
en = next(lang for lang in installed_languages if lang.code == "en")
vi = next(lang for lang in installed_languages if lang.code == "vi")
translator = en.get_translation(vi)

@app.route("/translate", methods=["POST"])
def translate():
    data = request.get_json()
    text = data.get("text", "").strip()

    if not text:
        return jsonify({"error": "Text rỗng"}), 400

    result = translator.translate(text)
    return jsonify({"translated_text": result})

@app.route('/dictionary', methods=['POST'])
def dictionary():
    data = request.get_json()
    word = data.get('word', '').strip().lower()

    if not word:
        return jsonify({'error': 'Word rỗng'}), 400

    url = f"https://api.dictionaryapi.dev/api/v2/entries/en/{word}"
    r = requests.get(url, timeout=10)

    if r.status_code != 200:
        return jsonify({'error': 'Không tìm thấy từ'}), 404

    entry = r.json()[0]
    meanings = []

    for m in entry.get('meanings', []):
        for d in m.get('definitions', []):
            meanings.append(d.get('definition'))

    return jsonify({
        "word": word,
        "phonetic": entry.get('phonetic', ''),
        "partOfSpeech": entry.get('meanings', [{}])[0].get('partOfSpeech', ''),
        "meanings": meanings
    })


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
