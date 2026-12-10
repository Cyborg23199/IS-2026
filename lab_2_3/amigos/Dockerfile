FROM python:3.12

ENV PYTHONUNBUFFERED=1

RUN mkdir /amigos
WORKDIR /amigos

COPY requirements.txt /amigos/requirements.txt
RUN pip install --no-cache-dir -r requirements.txt firebase-admin

COPY . /amigos

EXPOSE 5000
CMD ["/usr/local/bin/gunicorn", "-b", "0.0.0.0:5000", "-w", "4", "--capture-output", "lanzar:app"]